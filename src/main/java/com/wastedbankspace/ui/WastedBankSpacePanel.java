/*
 * BSD 2-Clause License
 *
 * Copyright (c) 2021, Riley McGee
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 *
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package com.wastedbankspace.ui;

import com.wastedbankspace.WastedBankSpaceConfig;
import com.wastedbankspace.model.StorageLocations;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;
import net.runelite.client.util.ImageUtil;
import net.runelite.client.util.LinkBrowser;
import net.runelite.client.util.Text;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import java.awt.*;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
public class WastedBankSpacePanel extends PluginPanel
{
	static final String DISCORD_URL = "https://discord.gg/c85DK83jWx";
	static final String GITHUB_URL = "https://github.com/mcgeer/WastedBankSpace";
	static final String DISCORD_TOOLTIP = "Wasted Bank Space on Discord: ask a question, make a suggestion or report a bug";
	static final String GITHUB_TOOLTIP = "Wasted Bank Space on GitHub: code, bug reports and requests";
	/** The logos fit this square, keeping their proportions (the brands forbid distorting them) */
	static final int LINK_ICON_SIZE = 16;
	private static final int LINK_BUTTON_SIZE = 24;

	private final WastedBankSpaceConfig config;
	private final JTextArea filtersEditor;
	private final JLabel numberOfItemsText;
	private final JButton showWastedButton;
	/** Under the show button: why it couldn't show the items, or nothing */
	private final JLabel showWastedHint;
	private final JList<String> data;
	private List<Integer> items;
	private final Function<Integer, String> locationText;
	private Document filterDoc;
	private final Consumer<String> filterUiCallback;

	public WastedBankSpacePanel(Client client, TooltipManager tooltipManager, WastedBankSpaceConfig config,
								ItemManager itemManager, Consumer<String> filterUi,
								Function<Integer, String> locationText,
								ScheduledExecutorService scheduledExecutorService,
								Runnable showWastedItems)
	{
		super();
		this.config = config;
		this.filterUiCallback = filterUi;
		this.locationText = locationText;

		setBorder(new EmptyBorder(10, 10, 10, 10));
		setLayout(new GridBagLayout());
		final GridBagConstraints c = new GridBagConstraints();
		c.fill = GridBagConstraints.HORIZONTAL;
		c.weightx = 1;
		c.gridx = 0;
		c.gridy = 0;

		/* TITLE, WITH THE DISCORD AND GITHUB BUTTONS */
		JLabel title = new JLabel("Wasted Bank Space");
		title.setFont(FontManager.getRunescapeBoldFont());
		title.setForeground(Color.WHITE);
		JPanel links = new JPanel(new GridLayout(1, 2, 4, 0));
		links.setOpaque(false);
		links.add(link("discord_white.png", "discord_blurple.png", DISCORD_TOOLTIP, DISCORD_URL));
		links.add(link("github_white.png", "github_green.png", GITHUB_TOOLTIP, GITHUB_URL));
		JPanel titleRow = new JPanel(new BorderLayout());
		titleRow.setOpaque(false);
		titleRow.setBorder(new EmptyBorder(0, 0, 8, 0));
		titleRow.add(title, BorderLayout.WEST);
		titleRow.add(links, BorderLayout.EAST);
		add(titleRow, c);
		c.gridy++;

		/* FILTERS */
		JLabel filtersLabel = new JLabel("Filters");

		filtersEditor = new JTextArea();
		String filterData = config.nonFlaggedItems();
		filtersEditor.setText(filterData);
		filtersEditor.setRows(6);
		filtersEditor.setLineWrap(true);
		filtersEditor.addFocusListener(new FocusListener()
		{
			private Future<?> updateFilterFuture = CompletableFuture.completedFuture(null);

			@Override
			public void focusGained(FocusEvent e)
			{

			}

			@Override
			public void focusLost(FocusEvent e)
			{
				this.updateFilterFuture.cancel(false);
				// The executor only waits; the filter text is read on the Swing thread
				this.updateFilterFuture = scheduledExecutorService.schedule(
					() -> SwingUtilities.invokeLater(WastedBankSpacePanel.this::updatePluginFilter),
					250,
					TimeUnit.MILLISECONDS);
			}

		});
		filtersEditor.setToolTipText("Format as comma separated values " +
			"\n Item ID, <OR> name of item ignore case");
		add(filtersLabel, c);
		c.gridy++;
		add(filtersEditor, c);
		c.gridy += 6;

		/* WASTED SLOTS PRINT */
		JLabel statsLabel = new JLabel("\nWasted Space Stats");
		numberOfItemsText = new JLabel("Please Visit Your Bank");

		data = new JList<String>()
		{
			public String getToolTipText(MouseEvent me)
			{
				int index = locationToIndex(me.getPoint());
				if (index > -1 && items != null)
				{
					return locationText.apply(items.get(index));
				}
				return null;
			}
		};
		data.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		data.setSelectedIndex(0);
		data.setVisibleRowCount(10);

		/* TIPS */
		final String tipTab = "    ";
		final String[] tips = new String[]{
			"\nTips",
			"1: Talk to the Wise Old Man",
			tipTab + "to remove Junk Quest Items",
			"2: Murky Matt combines ",
			tipTab + "jewelry charges",
			"3: Make item sets at the ge",
			"3.1: PHat and Mask can be combined",
			"4: Clue items in PoH (future update)",
			"5: Costumes, sets, and capes in PoH",
			"6: Store bolts in a bolt pouch"
		};


		/* SHOW WASTED ITEMS IN THE BANK */
		showWastedButton = new JButton("Show Wasted Items in Bank");
		showWastedButton.setToolTipText("Shows only the items wasting space in your open bank,"
			+ " like a tag tab would. Uses the wasted bank tag.");
		showWastedButton.addActionListener(e -> showWastedItems.run());
		showWastedHint = new JLabel();
		setShowWastedButtonVisible(config.showWastedButton());

		add(showWastedButton, c);
		c.gridy++;
		add(showWastedHint, c);
		c.gridy++;
		add(numberOfItemsText, c);
		c.gridy++;
		add(data, c);
		c.gridy++;
		for (String tipString : tips)
		{
			add(new JLabel(tipString), c);
			c.gridy++;
		}

	}

	/**
	 * A 24 px black square with a brand's white logo that turns to its color on hover, opening the link in the
	 * browser, as in the owner's other plugins.
	 */
	private static JLabel link(String restingFile, String hoverFile, String tooltip, String url)
	{
		BufferedImage restingLogo = logo(restingFile);
		ImageIcon resting = new ImageIcon(restingLogo);
		ImageIcon hovered = new ImageIcon(logoLike(hoverFile, restingLogo));
		JLabel label = new JLabel(resting);
		label.setOpaque(true);
		label.setBackground(Color.BLACK);
		label.setHorizontalAlignment(JLabel.CENTER);
		Dimension size = new Dimension(LINK_BUTTON_SIZE, LINK_BUTTON_SIZE);
		label.setPreferredSize(size);
		label.setMinimumSize(size);
		label.setMaximumSize(size);
		label.setToolTipText(tooltip);
		label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		label.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseClicked(MouseEvent e)
			{
				LinkBrowser.browse(url);
			}

			@Override
			public void mouseEntered(MouseEvent e)
			{
				label.setIcon(hovered);
			}

			@Override
			public void mouseExited(MouseEvent e)
			{
				label.setIcon(resting);
			}
		});
		return label;
	}

	/** A brand logo scaled to fit {@link #LINK_ICON_SIZE} square, keeping its proportions */
	static BufferedImage logo(String file)
	{
		BufferedImage image = ImageUtil.loadImageResource(WastedBankSpacePanel.class, file);
		double scale = Math.min((double) LINK_ICON_SIZE / image.getWidth(), (double) LINK_ICON_SIZE / image.getHeight());
		return ImageUtil.resizeImage(image, Math.max(1, (int) Math.round(image.getWidth() * scale)),
			Math.max(1, (int) Math.round(image.getHeight() * scale)));
	}

	/** The other version of a logo at exactly the size of the first, so hovering never shifts it by a pixel */
	static BufferedImage logoLike(String file, BufferedImage like)
	{
		return ImageUtil.resizeImage(ImageUtil.loadImageResource(WastedBankSpacePanel.class, file), like.getWidth(),
			like.getHeight());
	}

	public void setWastedBankSpaceItems(Set<Integer> item_ids)
	{
		log.debug("setWastedBankSpaceItems() called with items: {}", item_ids);
		log.debug("in setWastedBankSpaceItems, provided item_ids: {}", item_ids);

		// Build the ids and the names shown in one pass, so a row always maps back to its own item
		List<Integer> ids = new ArrayList<>(item_ids.size());
		Vector<String> names = new Vector<>(item_ids.size());
		for (int itemId : item_ids)
		{
			ids.add(itemId);
			names.add(StorageLocations.getStorableItemName(itemId));
		}
		this.items = ids;
		// Update number of items that can be moved
		numberOfItemsText.setText("Number of Items Wasting Space: " + this.items.size());
		data.setListData(names);
		this.updateUI();
	}

	/**
	 * Says why the show button couldn't show the wasted items, e.g. the bank isn't open; empty once it could.
	 */
	public void setShowWastedHint(String hint)
	{
		// As HTML so a long hint wraps at whole words instead of being cut off
		showWastedHint.setText(hint.isEmpty() ? "" : "<html>" + hint + "</html>");
	}

	/**
	 * Shows or hides the show button, with its hint, for the Show Wasted Items Button setting.
	 */
	public void setShowWastedButtonVisible(boolean visible)
	{
		showWastedButton.setVisible(visible);
		showWastedHint.setVisible(visible);
		if (!visible)
		{
			showWastedHint.setText("");
		}
		revalidate();
	}

	public void updatePluginFilter()
	{
		try
		{
			Document doc = filtersEditor.getDocument();
			String data = doc.getText(0, doc.getLength());
			// Save data to config
			config.nonFlaggedItems(data);

			// Update the UI with changed filters
			filterUiCallback.accept(data);
		}
		catch (BadLocationException ex)
		{
			// Should not get here
		}
	}

	public void removeFilteredItem(String item, int id)
	{
		Document doc = filtersEditor.getDocument();
		try
		{
			String data = doc.getText(0, doc.getLength());
			List<String> filtersReadOnly = Text.fromCSV(data);
			List<String> filters = filtersReadOnly.stream().collect(Collectors.toList());
			List<Integer> pop = new ArrayList<>();

			for (int i = 0; i < filters.size(); i++)
			{
				if (item.equalsIgnoreCase(filters.get(i))
					|| Integer.toString(id).equalsIgnoreCase(filters.get(i)))
				{
					// Add to start to loop reverse for no issues when popping
					pop.add(0, i);
				}
			}

			for (Integer i : pop)
			{
				filters.remove((int) i);
			}

			filtersEditor.setText(String.join(",", filters));
			updatePluginFilter();
		}
		catch (BadLocationException ex)
		{
			// Should not get here
		}

	}

	public void addFilteredItem(String item)
	{
		try
		{
			// ID isn't needed as the tool only adds the name for ease of reading by user
			Document doc = filtersEditor.getDocument();
			String data = doc.getText(0, doc.getLength());
			filtersEditor.setText(data + (data.isEmpty() ? "" : ",") + item);
			updatePluginFilter();
		}
		catch (BadLocationException ex)
		{
			// Should not get here
		}
	}

	public String getFilterdItemsText(){
		return filtersEditor.getText();
	}
}
