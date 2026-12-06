/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin;

import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.extra.AuctionHouse173;
import onzesmp.plugin.extra.AutoClicker176;
import onzesmp.plugin.extra.GemEndShop170;

public final class OnzeSMP176
extends OnzeSMP {
    @Override
    public void onEnable() {
        super.onEnable();
        GemEndShop170.init((Object)this);
        AuctionHouse173.init((Object)this);
        AutoClicker176.init(this);
    }
}

