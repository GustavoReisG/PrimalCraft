package grgs.primalcraft.client;

import net.minecraft.client.Minecraft;

/** Client-only guide openers. */
public final class ClientGuides
{
    private ClientGuides()
    {
    }

    public static void openSurvivalGuide()
    {
        Minecraft.getInstance().setScreen(new SurvivalGuideScreen());
    }
}
