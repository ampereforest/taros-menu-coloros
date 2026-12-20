.class public final Lcom/android/settings/dada/DirtyFlashPreference;
.super Lcom/android/settings/widget/LinkableSwitchPreference;

.field public widget:Landroid/view/View;

.method public constructor <init>(Landroid/content/Context;)V
    .locals 3
    invoke-direct {p0, p1}, Lcom/android/settings/widget/LinkableSwitchPreference;-><init>(Landroid/content/Context;)V
    const/4 v0, 0x0
    invoke-virtual {p0, v0}, Landroidx/preference/Preference;->setPersistent(Z)V
    invoke-virtual {p1}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;
    move-result-object v1
    const-string v2, "dada_pkgclean_done"
    invoke-static {v1, v2, v0}, Landroid/provider/Settings$Global;->getInt(Landroid/content/ContentResolver;Ljava/lang/String;I)I
    move-result v0
    invoke-direct {p0, v0}, Lcom/android/settings/dada/DirtyFlashPreference;->render(Z)V
    return-void
.end method

.method public onBindViewHolder(Landroidx/preference/q;)V
    .locals 1
    invoke-super {p0, p1}, Lcom/android/settings/widget/LinkableSwitchPreference;->onBindViewHolder(Landroidx/preference/q;)V
    const v0, 0x1020040
    invoke-virtual {p1, v0}, Landroidx/preference/q;->c(I)Landroid/view/View;
    move-result-object v0
    iput-object v0, p0, Lcom/android/settings/dada/DirtyFlashPreference;->widget:Landroid/view/View;
    return-void
.end method

.method private render(Z)V
    .locals 1
    invoke-virtual {p0, p1}, Lcom/android/settings/widget/LinkableSwitchPreference;->setChecked(Z)V
    if-eqz p1, :off
    const-string v0, "Dirty flash workaround has been done for this version"
    goto :summary
    :off
    const-string v0, "Clear package cache and reboot"
    :summary
    invoke-virtual {p0, v0}, Landroidx/preference/Preference;->setSummary(Ljava/lang/CharSequence;)V
    return-void
.end method

.method public save(Z)Z
    .locals 3
    invoke-virtual {p0}, Landroidx/preference/Preference;->getContext()Landroid/content/Context;
    move-result-object v0
    invoke-virtual {v0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;
    move-result-object v0
    const-string v1, "dada_pkgclean_done"
    invoke-static {v0, v1, p1}, Landroid/provider/Settings$Global;->putInt(Landroid/content/ContentResolver;Ljava/lang/String;I)Z
    move-result v2
    if-eqz v2, :end
    invoke-direct {p0, p1}, Lcom/android/settings/dada/DirtyFlashPreference;->render(Z)V
    if-eqz p1, :end
    const-string v1, "dada_pkgclean_request"
    invoke-static {v0, v1, p1}, Landroid/provider/Settings$Global;->putInt(Landroid/content/ContentResolver;Ljava/lang/String;I)Z
    move-result v2
    if-nez v2, :end
    const/4 v1, 0x0
    invoke-virtual {p0, v1}, Lcom/android/settings/dada/DirtyFlashPreference;->save(Z)Z
    :end
    return v2
.end method
