.class public Lcom/android/settings/dada/KenasSpiritStaffHelper;
.super Ljava/lang/Object;
.source "KenasSpiritStaffHelper.java"


# direct methods
.method public constructor <init>()V
    .registers 1

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static inject(Lcom/android/settings/HwSystemDashboardFragment;)V
    .registers 7

    if-nez p0, :cond_3

    return-void

    :cond_3
    invoke-virtual {p0}, Landroidx/preference/l;->getPreferenceScreen()Landroidx/preference/PreferenceScreen;

    move-result-object v0

    if-nez v0, :cond_a

    return-void

    :cond_a
    const-string v1, "kenas_spirit_staff"

    invoke-virtual {v0, v1}, Landroidx/preference/PreferenceGroup;->R(Ljava/lang/CharSequence;)Landroidx/preference/Preference;

    move-result-object v1

    if-eqz v1, :cond_13

    return-void

    :cond_13
    const-string v1, "system_update"

    invoke-virtual {v0, v1}, Landroidx/preference/PreferenceGroup;->R(Ljava/lang/CharSequence;)Landroidx/preference/Preference;

    move-result-object v1

    if-nez v1, :cond_1c

    return-void

    :cond_1c
    invoke-virtual {v1}, Landroidx/preference/Preference;->getContext()Landroid/content/Context;

    move-result-object v2

    if-nez v2, :cond_23

    return-void

    :cond_23
    invoke-virtual {v1}, Landroidx/preference/Preference;->getOrder()I

    move-result v3

    invoke-virtual {v0, v1}, Landroidx/preference/PreferenceGroup;->a0(Landroidx/preference/Preference;)Z

    new-instance v4, Lcom/hihonor/settingslib/preference/HwPreferenceCategory;

    invoke-direct {v4, v2}, Lcom/hihonor/settingslib/preference/HwPreferenceCategory;-><init>(Landroid/content/Context;)V

    const-string v5, "system_update_kena_category"

    invoke-virtual {v4, v5}, Landroidx/preference/Preference;->setKey(Ljava/lang/String;)V

    invoke-virtual {v4, v3}, Landroidx/preference/Preference;->setOrder(I)V

    invoke-virtual {v0, v4}, Landroidx/preference/PreferenceGroup;->Q(Landroidx/preference/Preference;)Z

    const/4 v5, 0x0

    invoke-virtual {v1, v5}, Landroidx/preference/Preference;->setOrder(I)V

    invoke-virtual {v4, v1}, Landroidx/preference/PreferenceGroup;->Q(Landroidx/preference/Preference;)Z

    new-instance v1, Lcom/hihonor/settingslib/preference/ArrowPreference;

    invoke-direct {v1, v2}, Lcom/hihonor/settingslib/preference/ArrowPreference;-><init>(Landroid/content/Context;)V

    const-string v5, "kenas_spirit_staff"

    invoke-virtual {v1, v5}, Landroidx/preference/Preference;->setKey(Ljava/lang/String;)V

    const-string v5, "Kena's Spirit Staff"

    invoke-virtual {v1, v5}, Landroidx/preference/Preference;->setTitle(Ljava/lang/CharSequence;)V

    const/4 v5, 0x1

    invoke-virtual {v1, v5}, Landroidx/preference/Preference;->setOrder(I)V

    const/4 v5, 0x0

    invoke-virtual {v1, v5}, Landroidx/preference/Preference;->setPersistent(Z)V

    invoke-virtual {v1, v5}, Landroidx/preference/Preference;->setIconSpaceReserved(Z)V

    const v5, 0x7f0d05b9

    invoke-virtual {v1, v5}, Landroidx/preference/Preference;->setLayoutResource(I)V

    const v5, 0x7f0d05c2

    invoke-virtual {v1, v5}, Landroidx/preference/Preference;->setWidgetLayoutResource(I)V

    new-instance v5, Lcom/android/settings/dada/KenasSpiritStaffHelper$ClickListener;

    invoke-direct {v5, p0}, Lcom/android/settings/dada/KenasSpiritStaffHelper$ClickListener;-><init>(Lcom/android/settings/HwSystemDashboardFragment;)V

    invoke-virtual {v1, v5}, Landroidx/preference/Preference;->setOnPreferenceClickListener(Landroidx/preference/Preference$e;)V

    invoke-virtual {v4, v1}, Landroidx/preference/PreferenceGroup;->Q(Landroidx/preference/Preference;)Z

    return-void
.end method
