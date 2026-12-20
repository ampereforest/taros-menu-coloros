.class public Lcom/android/settings/dada/KenasSpiritStaffAddons$DirtyFlashButtonListener;
.super Ljava/lang/Object;
.source "KenasSpiritStaffAddons.java"

# interfaces
.implements Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup$OnButtonClickListener;


# instance fields
.field private final target:Lcom/android/settings/dada/DirtyFlashPreference;


# direct methods
.method public constructor <init>(Lcom/android/settings/dada/DirtyFlashPreference;)V
    .registers 2

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcom/android/settings/dada/KenasSpiritStaffAddons$DirtyFlashButtonListener;->target:Lcom/android/settings/dada/DirtyFlashPreference;

    return-void
.end method


# virtual methods
.method public onButtonClick(ILcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData;)Z
    .registers 6

    const/16 v0, 0x64

    if-ne p1, v0, :cond_16

    iget-object v0, p0, Lcom/android/settings/dada/KenasSpiritStaffAddons$DirtyFlashButtonListener;->target:Lcom/android/settings/dada/DirtyFlashPreference;

    const/4 v1, 0x1
    invoke-virtual {v0, v1}, Lcom/android/settings/dada/DirtyFlashPreference;->save(Z)Z

    :cond_16
    const/4 v0, 0x0

    return v0
.end method
