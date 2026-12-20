.class Lcom/android/settings/dada/KenasSpiritStaffHelper$ClickListener;
.super Ljava/lang/Object;
.source "KenasSpiritStaffHelper.java"

# interfaces
.implements Landroidx/preference/Preference$e;


# instance fields
.field private final mFragment:Lcom/android/settings/HwSystemDashboardFragment;


# direct methods
.method constructor <init>(Lcom/android/settings/HwSystemDashboardFragment;)V
    .registers 2

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcom/android/settings/dada/KenasSpiritStaffHelper$ClickListener;->mFragment:Lcom/android/settings/HwSystemDashboardFragment;

    return-void
.end method


# virtual methods
.method public onPreferenceClick(Landroidx/preference/Preference;)Z
    .registers 6

    iget-object v0, p0, Lcom/android/settings/dada/KenasSpiritStaffHelper$ClickListener;->mFragment:Lcom/android/settings/HwSystemDashboardFragment;

    invoke-virtual {v0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;

    move-result-object v0

    if-nez v0, :cond_a

    const/4 v0, 0x0

    return v0

    :cond_a
    new-instance v1, Landroid/content/Intent;

    const-class v2, Lcom/hihonor/settingslib/SubSettings;

    invoke-direct {v1, v0, v2}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    const-string v2, ":settings:show_fragment"

    const-string v3, "com.android.settings.dada.KenasSpiritStaffFragment"

    invoke-virtual {v1, v2, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    const-string v2, ":settings:show_fragment_title"

    const-string v3, "Kena's Spirit Staff"

    invoke-virtual {v1, v2, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    invoke-virtual {v0, v1}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V

    const/4 v0, 0x1

    return v0
.end method
