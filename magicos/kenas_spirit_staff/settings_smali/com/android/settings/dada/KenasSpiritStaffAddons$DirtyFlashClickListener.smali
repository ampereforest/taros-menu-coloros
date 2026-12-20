.class public Lcom/android/settings/dada/KenasSpiritStaffAddons$DirtyFlashClickListener;
.super Ljava/lang/Object;
.source "KenasSpiritStaffAddons.java"

# interfaces
.implements Landroidx/preference/Preference$d;


# instance fields
.field private mPopup:Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup;


# direct methods
.method public constructor <init>()V
    .registers 1

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public onPreferenceChange(Landroidx/preference/Preference;Ljava/lang/Object;)Z
    .locals 10
    check-cast p1, Lcom/android/settings/dada/DirtyFlashPreference;
    check-cast p2, Ljava/lang/Boolean;
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z
    move-result v0
    if-nez v0, :confirm
    invoke-virtual {p1, v0}, Lcom/android/settings/dada/DirtyFlashPreference;->save(Z)Z
    move-result v0
    return v0

    :confirm
    iget-object v7, p1, Lcom/android/settings/dada/DirtyFlashPreference;->widget:Landroid/view/View;
    if-nez v7, :bound
    const/4 v0, 0x0
    return v0
    :bound
    invoke-virtual {p1}, Landroidx/preference/Preference;->getContext()Landroid/content/Context;
    move-result-object v0
    iget-object v1, p0, Lcom/android/settings/dada/KenasSpiritStaffAddons$DirtyFlashClickListener;->mPopup:Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup;

    if-eqz v1, :cond_13

    invoke-virtual {v1}, Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup;->dismiss()V

    :cond_13
    new-instance v1, Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup;

    sget-object v2, Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup$ThemeMode;->FOLLOW_SYSTEM_NORMAL:Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup$ThemeMode;

    invoke-direct {v1, v0, v2}, Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup;-><init>(Landroid/content/Context;Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup$ThemeMode;)V

    iput-object v1, p0, Lcom/android/settings/dada/KenasSpiritStaffAddons$DirtyFlashClickListener;->mPopup:Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup;

    new-instance v2, Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupContentData$Builder;

    invoke-direct {v2}, Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupContentData$Builder;-><init>()V

    const-string v3, "Do workaround & reboot now?"

    invoke-virtual {v2, v3}, Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupContentData$Builder;->setContent(Ljava/lang/CharSequence;)Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupContentData$Builder;

    move-result-object v2

    invoke-virtual {v2}, Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupContentData$Builder;->build()Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupContentData;

    move-result-object v2

    invoke-virtual {v1, v2}, Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup;->setContentData(Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupContentData;)Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup;

    const/4 v2, 0x1

    invoke-virtual {v1, v2}, Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup;->setCancelable(Z)Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup;

    new-instance v3, Ljava/util/ArrayList;

    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    new-instance v4, Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData$Builder;

    invoke-direct {v4}, Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData$Builder;-><init>()V

    const/4 v5, -0x1

    invoke-virtual {v4, v5}, Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData$Builder;->setId(I)Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData$Builder;

    move-result-object v4

    const-string v5, "Not now"

    invoke-virtual {v4, v5}, Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData$Builder;->setText(Ljava/lang/CharSequence;)Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData$Builder;

    move-result-object v4

    sget-object v6, Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData$ButtonType;->NORMAL:Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData$ButtonType;

    invoke-virtual {v4, v6}, Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData$Builder;->setType(Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData$ButtonType;)Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData$Builder;

    move-result-object v4

    invoke-virtual {v4}, Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData$Builder;->build()Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData;

    move-result-object v4

    invoke-interface {v3, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v4, Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData$Builder;

    invoke-direct {v4}, Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData$Builder;-><init>()V

    const/16 v5, 0x64

    invoke-virtual {v4, v5}, Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData$Builder;->setId(I)Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData$Builder;

    move-result-object v4

    const-string v5, "Yes & reboot"

    invoke-virtual {v4, v5}, Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData$Builder;->setText(Ljava/lang/CharSequence;)Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData$Builder;

    move-result-object v4

    invoke-virtual {v4, v6}, Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData$Builder;->setType(Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData$ButtonType;)Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData$Builder;

    move-result-object v4

    invoke-virtual {v4}, Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData$Builder;->build()Lcom/hihonor/uikit/hnfollowhandpopup/data/follow/FollowPopupButtonData;

    move-result-object v4

    invoke-interface {v3, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    invoke-virtual {v1, v3}, Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup;->setButtons(Ljava/util/List;)Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup;

    new-instance v3, Lcom/android/settings/dada/KenasSpiritStaffAddons$DirtyFlashButtonListener;

    invoke-direct {v3, p1}, Lcom/android/settings/dada/KenasSpiritStaffAddons$DirtyFlashButtonListener;-><init>(Lcom/android/settings/dada/DirtyFlashPreference;)V

    invoke-virtual {v1, v3}, Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup;->setOnButtonClickListener(Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup$OnButtonClickListener;)Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup;

    invoke-virtual {v1, v7}, Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup;->setAnchorView(Landroid/view/View;)V

    new-instance v3, Lcom/hihonor/uikit/hnfollowhandpopup/widget/FollowHandConfig$Builder;

    invoke-direct {v3}, Lcom/hihonor/uikit/hnfollowhandpopup/widget/FollowHandConfig$Builder;-><init>()V

    sget-object v4, Lcom/hihonor/uikit/hnfollowhandpopup/widget/enums/PopupDirection;->AUTO:Lcom/hihonor/uikit/hnfollowhandpopup/widget/enums/PopupDirection;

    invoke-virtual {v3, v4}, Lcom/hihonor/uikit/hnfollowhandpopup/widget/FollowHandConfig$Builder;->setDirection(Lcom/hihonor/uikit/hnfollowhandpopup/widget/enums/PopupDirection;)Lcom/hihonor/uikit/hnfollowhandpopup/widget/FollowHandConfig$Builder;

    move-result-object v3

    const/4 v4, 0x0

    invoke-virtual {v3, v4}, Lcom/hihonor/uikit/hnfollowhandpopup/widget/FollowHandConfig$Builder;->setArrowVisible(Z)Lcom/hihonor/uikit/hnfollowhandpopup/widget/FollowHandConfig$Builder;

    move-result-object v3

    invoke-virtual {v3}, Lcom/hihonor/uikit/hnfollowhandpopup/widget/FollowHandConfig$Builder;->build()Lcom/hihonor/uikit/hnfollowhandpopup/widget/FollowHandConfig;

    move-result-object v3

    invoke-virtual {v1, v3}, Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup;->setFollowHandConfig(Lcom/hihonor/uikit/hnfollowhandpopup/widget/FollowHandConfig;)Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup;

    sget-object v3, Lcom/hihonor/uikit/transparency/style/StyleType;->b:Lcom/hihonor/uikit/transparency/style/StyleType;

    sget-object v4, Lcom/hihonor/android/widget/transparency/effect/SceneType;->General:Lcom/hihonor/android/widget/transparency/effect/SceneType;

    invoke-virtual {v4}, Lcom/hihonor/android/widget/transparency/effect/SceneType;->getMode()I

    move-result v4

    invoke-virtual {v1, v3, v4}, Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup;->setViewStyleWithScenes(Lcom/hihonor/uikit/transparency/style/StyleType;I)V

    invoke-virtual {v1}, Lcom/hihonor/uikit/hnfollowhandpopup/widget/HnFollowHandPopup;->show()V

    const/4 v2, 0x0
    return v2
.end method
