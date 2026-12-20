.class public Lcom/android/settings/dada/KenasSpiritStaffAddons$DirtyFlashButtonListener;
.super Ljava/lang/Object;
.source "KenasSpiritStaffAddons.java"

# interfaces
.implements Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup$OnButtonClickListener;


# instance fields
.field private final mContext:Landroid/content/Context;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .registers 2

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcom/android/settings/dada/KenasSpiritStaffAddons$DirtyFlashButtonListener;->mContext:Landroid/content/Context;

    return-void
.end method


# virtual methods
.method public onButtonClick(ILcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData;)Z
    .registers 6

    const/16 v0, 0x64

    if-ne p1, v0, :cond_16

    iget-object v0, p0, Lcom/android/settings/dada/KenasSpiritStaffAddons$DirtyFlashButtonListener;->mContext:Landroid/content/Context;

    invoke-virtual {v0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    move-result-object v0

    const-string v1, "dada_pkgclean_request"

    const/4 v2, 0x1

    invoke-static {v0, v1, v2}, Landroid/provider/Settings$Global;->putInt(Landroid/content/ContentResolver;Ljava/lang/String;I)Z

    :cond_16
    const/4 v0, 0x0

    return v0
.end method
