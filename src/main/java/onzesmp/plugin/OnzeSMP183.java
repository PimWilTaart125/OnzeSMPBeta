/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin;

import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.extra.AuctionHouse173;
import onzesmp.plugin.extra.AutoClicker176;
import onzesmp.plugin.extra.CommunityFun185;
import onzesmp.plugin.extra.GemEndShop170;
import onzesmp.plugin.extra.JailOfflinePersistence181;
import onzesmp.plugin.extra.StaffExpansion182;
import onzesmp.plugin.extra.StaffWarpChestClaim183;

public final class OnzeSMP183
extends OnzeSMP {
    @Override
    public void onEnable() {
        super.onEnable();
        GemEndShop170.init((Object)this);
        AuctionHouse173.init((Object)this);
        AutoClicker176.init(this);
        JailOfflinePersistence181.init(this);
        StaffExpansion182.init(this);
        StaffWarpChestClaim183.init(this);
        CommunityFun185.init(this);
    }
}

