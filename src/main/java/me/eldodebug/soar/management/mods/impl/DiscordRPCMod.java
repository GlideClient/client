package me.eldodebug.soar.management.mods.impl;

import com.glideclient.integrations.discord.RichPresence;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModCategory;
import me.eldodebug.soar.management.nanovg.font.Icons;

public class DiscordRPCMod extends Mod {

	private final RichPresence richPresence = new RichPresence();
	
	public DiscordRPCMod() {
		super(Icons.DISCORD, TranslateText.DISCORD_RPC, TranslateText.DISCORD_RPC_DESCRIPTION, ModCategory.OTHER, "", false);
	}

	@Override
	public void onEnable() {
		super.onEnable();
		richPresence.start();
	}
	
	@Override
	public void onDisable() {
		super.onDisable();
		richPresence.stop();
	}

	public RichPresence getRichPresence() {
		return richPresence;
	}
}
