/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin;

import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.extra.AuctionHouse173;
import onzesmp.plugin.extra.GemEndShop170;

public final class OnzeSMP173
extends OnzeSMP {
    @Override
    public void onEnable() {
        super.onEnable();
        GemEndShop170.init((Object)this);
        AuctionHouse173.init((Object)this);
    }
}

