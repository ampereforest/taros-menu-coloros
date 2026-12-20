.class public Lcom/android/settings/dada/KenasSpiritStaffFragment;
.super Lcom/hihonor/settingslib/SettingsPreferenceFragment;
.source "KenasSpiritStaffFragment.java"


# direct methods
.method public constructor <init>()V
    .registers 1

    invoke-direct {p0}, Lcom/hihonor/settingslib/SettingsPreferenceFragment;-><init>()V

    return-void
.end method


# virtual methods
.method public getMetricsCategory()I
    .registers 2

    const v0, 0x186a0

    return v0
.end method

.method public onCreate(Landroid/os/Bundle;)V
    .registers 10

    invoke-super {p0, p1}, Lcom/hihonor/settingslib/SettingsPreferenceFragment;->onCreate(Landroid/os/Bundle;)V

    invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;

    move-result-object v0

    if-eqz v0, :cond_e

    const-string v1, "Kena's Spirit Staff"

    invoke-virtual {v0, v1}, Landroid/app/Activity;->setTitle(Ljava/lang/CharSequence;)V

    :cond_e
    invoke-virtual {p0}, Lcom/hihonor/settingslib/core/b;->getPrefContext()Landroid/content/Context;

    move-result-object v0

    if-nez v0, :cond_15

    return-void

    :cond_15
    invoke-virtual {p0}, Landroidx/preference/l;->getPreferenceManager()Landroidx/preference/o;

    move-result-object v1

    invoke-virtual {v1, v0}, Landroidx/preference/o;->a(Landroid/content/Context;)Landroidx/preference/PreferenceScreen;

    move-result-object v1

    const-string v2, "Kena's Spirit Staff"

    invoke-virtual {v1, v2}, Landroidx/preference/Preference;->setTitle(Ljava/lang/CharSequence;)V

    new-instance v2, Lcom/hihonor/settingslib/preference/HwPreferenceCategory;

    invoke-direct {v2, v0}, Lcom/hihonor/settingslib/preference/HwPreferenceCategory;-><init>(Landroid/content/Context;)V

    const-string v3, "kena_memkiller_category"

    invoke-virtual {v2, v3}, Landroidx/preference/Preference;->setKey(Ljava/lang/String;)V

    invoke-virtual {v1, v2}, Landroidx/preference/PreferenceGroup;->Q(Landroidx/preference/Preference;)Z

    new-instance v3, Lcom/android/settings/dada/KenasSpiritStaffPreference;

    invoke-direct {v3, v0}, Lcom/android/settings/dada/KenasSpiritStaffPreference;-><init>(Landroid/content/Context;)V

    invoke-virtual {v2, v3}, Landroidx/preference/PreferenceGroup;->Q(Landroidx/preference/Preference;)Z

    new-instance v3, Lcom/android/settings/widget/LinkableSwitchPreference;
    invoke-direct {v3, v0}, Lcom/android/settings/widget/LinkableSwitchPreference;-><init>(Landroid/content/Context;)V
    const-string v4, "kena_disable_cutout"
    invoke-virtual {v3, v4}, Landroidx/preference/Preference;->setKey(Ljava/lang/String;)V
    const-string v4, "Disable cutout"
    invoke-virtual {v3, v4}, Landroidx/preference/Preference;->setTitle(Ljava/lang/CharSequence;)V
    const-string v4, "Hide the punch-hole cutout area"
    invoke-virtual {v3, v4}, Landroidx/preference/Preference;->setSummary(Ljava/lang/CharSequence;)V
    const/4 v4, 0x0
    invoke-virtual {v3, v4}, Landroidx/preference/Preference;->setPersistent(Z)V
    const/4 v6, 0x0
    invoke-virtual {v0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;
    move-result-object v5
    const-string v4, "cos17_disable_cutout"
    invoke-static {v5, v4, v6}, Landroid/provider/Settings$Global;->getInt(Landroid/content/ContentResolver;Ljava/lang/String;I)I
    move-result v5
    invoke-virtual {v3, v5}, Lcom/android/settings/widget/LinkableSwitchPreference;->setChecked(Z)V
    new-instance v4, Lcom/android/settings/dada/KenasSpiritStaffAddons$CutoutListener;
    invoke-direct {v4}, Lcom/android/settings/dada/KenasSpiritStaffAddons$CutoutListener;-><init>()V
    invoke-virtual {v3, v4}, Landroidx/preference/Preference;->setOnPreferenceChangeListener(Landroidx/preference/Preference$d;)V
    invoke-virtual {v2, v3}, Landroidx/preference/PreferenceGroup;->Q(Landroidx/preference/Preference;)Z

    new-instance v3, Lcom/hihonor/settingslib/preference/ArrowPreference;
    invoke-direct {v3, v0}, Lcom/hihonor/settingslib/preference/ArrowPreference;-><init>(Landroid/content/Context;)V
    const-string v4, "kena_dirty_flash"
    invoke-virtual {v3, v4}, Landroidx/preference/Preference;->setKey(Ljava/lang/String;)V
    const-string v4, "Dirty flash workaround"
    invoke-virtual {v3, v4}, Landroidx/preference/Preference;->setTitle(Ljava/lang/CharSequence;)V
    const-string v4, "Clear package cache and reboot"
    invoke-virtual {v3, v4}, Landroidx/preference/Preference;->setSummary(Ljava/lang/CharSequence;)V
    const/4 v4, 0x0
    invoke-virtual {v3, v4}, Landroidx/preference/Preference;->setPersistent(Z)V
    new-instance v4, Lcom/android/settings/dada/KenasSpiritStaffAddons$DirtyFlashClickListener;
    invoke-direct {v4}, Lcom/android/settings/dada/KenasSpiritStaffAddons$DirtyFlashClickListener;-><init>()V
    invoke-virtual {v3, v4}, Landroidx/preference/Preference;->setOnPreferenceClickListener(Landroidx/preference/Preference$e;)V
    invoke-virtual {v2, v3}, Landroidx/preference/PreferenceGroup;->Q(Landroidx/preference/Preference;)Z

    invoke-virtual {p0, v1}, Lcom/hihonor/settingslib/SettingsPreferenceFragment;->setPreferenceScreen(Landroidx/preference/PreferenceScreen;)V

    return-void
.end method
