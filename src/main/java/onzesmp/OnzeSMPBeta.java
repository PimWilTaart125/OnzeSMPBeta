package onzesmp;

import onzesmp.feature.bounty.FeaturePatch230;
import onzesmp.feature.gemshop.PlaceableGemSpawnerSystem;
import onzesmp.feature.rewards.Season1Features;
import onzesmp.feature.settings.Community196;
import onzesmp.feature.tags.TagSystem;
import onzesmp.feature.vouchers.VoucherSystem;
import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.extra.AuctionHouse173;
import onzesmp.plugin.extra.AutoClicker176;
import onzesmp.plugin.extra.CommunityFun185;
import onzesmp.plugin.extra.GemEndShop170;
import onzesmp.plugin.extra.JailOfflinePersistence181;
import onzesmp.plugin.extra.SocialPlus186;
import onzesmp.plugin.extra.StaffExpansion182;
import onzesmp.plugin.extra.StaffWarpChestClaim183;
import onzesmp.plugin.update.ClaimSettings229;
import onzesmp.plugin.update.OrdersUpdate;
import onzesmp.plugin.update.StaffRecords194;
import onzesmp.plugin.update.StaffSetup198;
import onzesmp.plugin.update.Survival195;

/**
 * Entry point of the OnzeSMPBeta plugin (Paper 1.21.11).
 *
 * <p>Wiring happens in two phases:</p>
 * <ol>
 *   <li>{@link OnzeSMP#onEnable()} registers the core survival systems (homes, warps, jails,
 *       claims, economy, chat, moderation) plus the legacy "extra" feature bootstrap;</li>
 *   <li>{@link #onEnable()} then installs the newer feature patches, each of which lives in its
 *       own {@code onzesmp.feature.*} package (or, for not-yet-migrated patches, in the legacy
 *       {@code onzesmp.plugin.update} package).</li>
 * </ol>
 *
 * <p>When migrating a patch into {@code onzesmp.feature.*}, update its {@code install(...)} call
 * here and delete the corresponding entry from the legacy package. Feature behaviour, commands and
 * Dutch player-facing text must stay identical while migrating.</p>
 */
public final class OnzeSMPBeta extends OnzeSMP {

    /** Enables the legacy "extra" systems from version 1.14.x (shops, auctions, staff tools). */
    private void enableLegacyExtras() {
        GemEndShop170.init(this);
        AuctionHouse173.init(this);
        AutoClicker176.init(this);
        JailOfflinePersistence181.init(this);
        StaffExpansion182.init(this);
        StaffWarpChestClaim183.init(this);
        CommunityFun185.init(this);
        SocialPlus186.init(this);
    }

    @Override
    public void onEnable() {
        // Phase 1: core systems + legacy extras (formerly OnzeSMP186.onEnableOriginal192).
        super.onEnable();
        enableLegacyExtras();

        // Phase 2: feature patches, oldest first. Each install() call is idempotent per restart
        // and registers its own commands, listeners and tasks.
        OrdersUpdate.install(this);
        StaffRecords194.install(this);
        Survival195.install(this);
        Community196.install(this);
        StaffSetup198.install(this);
        Season1Features.install(this);
        ClaimSettings229.install(this);
        FeaturePatch230.install(this);
        VoucherSystem.install(this);
        TagSystem.install(this);
        PlaceableGemSpawnerSystem.init(this);
    }
}
