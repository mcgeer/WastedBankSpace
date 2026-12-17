/*
 * BSD 2-Clause License
 *
 * Copyright (c) 2026, Brettgod1355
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

package com.wastedbankspace;

/**
 * The one line said in chat after the Plugin Hub updates the plugin, saying what the new version brings.
 */
final class WhatsNew
{
	/** This release; a test keeps it equal to the version in build.gradle */
	static final String VERSION = "1.1";

	/**
	 * What this release brings, in a few words. Rewritten for every release; leave it empty for a release not worth
	 * a line (a fix, a wording change) and nothing is said.
	 */
	static final String NOTE = "hover a flagged item to see every place it can go, show only your wasted items with"
		+ " one click, and mark STASH unit and house items";

	private WhatsNew()
	{
	}

	/**
	 * The line to say, or null. A fresh install hears nothing. Versions before 1.1 stored no version, so a filter the
	 * player saved is what shows the plugin was used before; RuneLite stores every other setting's default before the
	 * plugin starts, so those prove nothing.
	 *
	 * @param lastVersion the version that last said its line, or null or empty when none was saved
	 * @param usedBefore  whether the plugin was used before this version (see {@link #usedBefore})
	 */
	static String message(String lastVersion, boolean usedBefore)
	{
		if (VERSION.equals(lastVersion) || NOTE.isEmpty())
		{
			return null;
		}
		boolean noVersionSaved = lastVersion == null || lastVersion.isEmpty();
		if (noVersionSaved && !usedBefore)
		{
			return null;
		}
		return "Wasted Bank Space updated to " + VERSION + ": " + NOTE + ".";
	}

	/**
	 * @param savedFilter the player's saved list of items not to flag, which only the player ever writes
	 */
	static boolean usedBefore(String savedFilter)
	{
		return savedFilter != null && !savedFilter.trim().isEmpty();
	}
}
