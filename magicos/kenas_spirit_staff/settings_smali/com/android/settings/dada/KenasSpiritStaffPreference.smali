.class public Lcom/android/settings/dada/KenasSpiritStaffPreference;
.super Lcom/hihonor/settingslib/preference/HwPreference;
.source "KenasSpiritStaffPreference.java"

# interfaces
.implements Landroid/widget/CompoundButton$OnCheckedChangeListener;
.implements Lcom/hihonor/uikit/hwseekbar/widget/HwSeekBar$i;


# static fields
.field private static final PROP_ENABLED:Ljava/lang/String; = "persist.sys.dada.disable_mem_killer"
.field private static final PROP_FLOOR:Ljava/lang/String; = "persist.sys.dada.mem_killer_floor_mb"


# instance fields
.field private mDivider:Landroid/view/View;
.field private mEnabled:Z
.field private mFloorMb:I
.field private mLastStepMs:J
.field private mSeekBar:Lcom/hihonor/uikit/hwseekbar/widget/HwSeekBar;
.field private mSliderRow:Landroid/widget/LinearLayout;
.field private mSummaryView:Landroid/widget/TextView;
.field private mSwitch:Lcom/hihonor/uikit/phone/hwswitch/widget/HwSwitch;
.field private mUpdating:Z


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .registers 3

    invoke-direct {p0, p1}, Lcom/hihonor/settingslib/preference/HwPreference;-><init>(Landroid/content/Context;)V

    const/4 v0, 0x0

    iput-boolean v0, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mUpdating:Z

    const-string v0, "kena_memkiller_pref"

    invoke-virtual {p0, v0}, Landroidx/preference/Preference;->setKey(Ljava/lang/String;)V

    const-string v0, "Disable memory killer"

    invoke-virtual {p0, v0}, Landroidx/preference/Preference;->setTitle(Ljava/lang/CharSequence;)V

    const/4 v0, 0x0

    invoke-virtual {p0, v0}, Landroidx/preference/Preference;->setPersistent(Z)V

    const v0, 0x7f0d0826

    invoke-virtual {p0, v0}, Landroidx/preference/Preference;->setLayoutResource(I)V

    const v0, 0x7f0d05da

    invoke-virtual {p0, v0}, Landroidx/preference/Preference;->setWidgetLayoutResource(I)V

    invoke-direct {p0}, Lcom/android/settings/dada/KenasSpiritStaffPreference;->readState()V

    invoke-direct {p0}, Lcom/android/settings/dada/KenasSpiritStaffPreference;->formatSummary()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {p0, v0}, Landroidx/preference/Preference;->setSummary(Ljava/lang/CharSequence;)V

    return-void
.end method

.method private formatSummary()Ljava/lang/String;
    .registers 3

    iget-boolean v0, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mEnabled:Z

    if-nez v0, :cond_7

    const-string v0, "Off \u2014 using default system memory killer"

    return-object v0

    :cond_7
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const-string v1, "Active \u2014 floor: "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    iget v1, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mFloorMb:I

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string v1, " MB"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    iget v1, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mFloorMb:I

    if-nez v1, :cond_24

    const-string v1, " (minimum killing)"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    :cond_24
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    return-object v0
.end method

.method private readState()V
    .registers 4

    const-string v0, "persist.sys.dada.disable_mem_killer"

    const/4 v1, 0x0

    invoke-static {v0, v1}, Landroid/os/SystemProperties;->getInt(Ljava/lang/String;I)I

    move-result v0

    const/4 v2, 0x1

    if-ne v0, v2, :cond_b

    move v1, v2

    :cond_b
    iput-boolean v1, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mEnabled:Z

    const-string v0, "persist.sys.dada.mem_killer_floor_mb"

    const/16 v1, 0x1f4

    invoke-static {v0, v1}, Landroid/os/SystemProperties;->getInt(Ljava/lang/String;I)I

    move-result v0

    if-gez v0, :cond_18

    const/4 v0, 0x0

    :cond_18
    if-le v0, v1, :cond_1b

    move v0, v1

    :cond_1b
    iput v0, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mFloorMb:I

    return-void
.end method

.method private updateSliderVisibility(Z)V
    .registers 4

    if-eqz p1, :cond_4

    const/4 v0, 0x0

    goto :goto_6

    :cond_4
    const/16 v0, 0x8

    :goto_6
    iget-object v1, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mSliderRow:Landroid/widget/LinearLayout;

    if-eqz v1, :cond_d

    invoke-virtual {v1, v0}, Landroid/widget/LinearLayout;->setVisibility(I)V

    :cond_d
    iget-object v1, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mDivider:Landroid/view/View;

    if-eqz v1, :cond_14

    invoke-virtual {v1, v0}, Landroid/view/View;->setVisibility(I)V

    :cond_14
    return-void
.end method

.method private updateSummaryText()V
    .registers 3

    invoke-direct {p0}, Lcom/android/settings/dada/KenasSpiritStaffPreference;->formatSummary()Ljava/lang/String;

    move-result-object v0

    iget-object v1, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mSummaryView:Landroid/widget/TextView;

    if-eqz v1, :cond_f

    invoke-virtual {v1, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const/4 v0, 0x0

    invoke-virtual {v1, v0}, Landroid/view/View;->setVisibility(I)V

    :cond_f
    return-void
.end method


# virtual methods
.method public a(Lcom/hihonor/uikit/hwseekbar/widget/HwSeekBar;IZ)V
    .registers 10

    iget-boolean v0, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mUpdating:Z

    if-eqz v0, :cond_5

    return-void

    :cond_5
    if-gez p2, :cond_8

    const/4 p2, 0x0

    :cond_8
    const/16 v0, 0x1f4

    if-le p2, v0, :cond_d

    move p2, v0

    :cond_d
    add-int/lit8 v1, p2, 0x19

    div-int/lit8 v1, v1, 0x32

    mul-int/lit8 v1, v1, 0x32

    if-le v1, v0, :cond_16

    move v1, v0

    :cond_16
    iget v0, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mFloorMb:I

    if-eq v0, v1, :cond_28

    iput v1, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mFloorMb:I

    if-eqz p3, :cond_edge_done

    if-eqz v1, :cond_edge_fire

    const/16 v0, 0x1f4

    if-eq v1, v0, :cond_edge_fire

    # Dynamic step haptic: dt >= 120 ms -> soft discrete detent, dt < 120 ms -> light continuous tick
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v2

    iget-wide v4, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mLastStepMs:J

    sub-long v4, v2, v4

    iput-wide v2, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mLastStepMs:J

    const-wide/16 v2, 0x78

    cmp-long v0, v4, v2

    if-ltz v0, :cond_step_fast

    const-string v0, "haptic.common.picker_light"

    invoke-static {p1, v0}, Lzl/e;->e(Landroid/view/View;Ljava/lang/String;)Z

    goto :cond_edge_done

    :cond_step_fast
    const-string v0, "haptic.common.tick"

    invoke-static {p1, v0}, Lzl/e;->e(Landroid/view/View;Ljava/lang/String;)Z

    goto :cond_edge_done

    :cond_edge_fire
    const-string v0, "haptic.common.slider_continue"

    invoke-static {p1, v0}, Lzl/e;->e(Landroid/view/View;Ljava/lang/String;)Z

    invoke-static {p1}, Lcom/android/settings/dada/EdgeSound;->play(Landroid/view/View;)V

    :cond_edge_done
    const-string v0, "persist.sys.dada.mem_killer_floor_mb"

    invoke-static {v1}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    move-result-object v1

    invoke-static {v0, v1}, Landroid/os/SystemProperties;->set(Ljava/lang/String;Ljava/lang/String;)V

    invoke-direct {p0}, Lcom/android/settings/dada/KenasSpiritStaffPreference;->updateSummaryText()V

    :cond_28
    return-void
.end method

.method public b(Lcom/hihonor/uikit/hwseekbar/widget/HwSeekBar;)V
    .registers 2

    return-void
.end method

.method public c(Lcom/hihonor/uikit/hwseekbar/widget/HwSeekBar;)V
    .registers 4

    iget-object v0, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mSeekBar:Lcom/hihonor/uikit/hwseekbar/widget/HwSeekBar;

    if-eqz v0, :cond_12

    const/4 v1, 0x1

    iput-boolean v1, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mUpdating:Z

    iget v1, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mFloorMb:I

    invoke-virtual {v0, v1}, Lcom/hihonor/uikit/hwseekbar/widget/HwSeekBar;->setProgress(I)V

    const/4 v0, 0x0

    iput-boolean v0, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mUpdating:Z

    :cond_12
    invoke-direct {p0}, Lcom/android/settings/dada/KenasSpiritStaffPreference;->updateSummaryText()V

    return-void
.end method

.method public onBindViewHolder(Landroidx/preference/q;)V
    .registers 5

    if-nez p1, :cond_3

    return-void

    :cond_3
    invoke-super {p0, p1}, Lcom/hihonor/settingslib/preference/HwPreference;->onBindViewHolder(Landroidx/preference/q;)V

    iget-object v0, p1, Landroidx/recyclerview/widget/RecyclerView$ViewHolder;->itemView:Landroid/view/View;

    if-eqz v0, :cond_e

    const/4 v1, 0x0

    invoke-virtual {v0, v1}, Landroid/view/View;->setClickable(Z)V

    :cond_e
    invoke-direct {p0}, Lcom/android/settings/dada/KenasSpiritStaffPreference;->readState()V

    const v0, 0x1020010

    invoke-virtual {p1, v0}, Landroidx/preference/q;->c(I)Landroid/view/View;

    move-result-object v0

    check-cast v0, Landroid/widget/TextView;

    iput-object v0, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mSummaryView:Landroid/widget/TextView;

    invoke-direct {p0}, Lcom/android/settings/dada/KenasSpiritStaffPreference;->updateSummaryText()V

    const v0, 0x1020040

    invoke-virtual {p1, v0}, Landroidx/preference/q;->c(I)Landroid/view/View;

    move-result-object v0

    check-cast v0, Lcom/hihonor/uikit/phone/hwswitch/widget/HwSwitch;

    iput-object v0, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mSwitch:Lcom/hihonor/uikit/phone/hwswitch/widget/HwSwitch;

    const v0, 0x7f0a0681

    invoke-virtual {p1, v0}, Landroidx/preference/q;->c(I)Landroid/view/View;

    move-result-object v0

    check-cast v0, Landroid/widget/LinearLayout;

    iput-object v0, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mSliderRow:Landroid/widget/LinearLayout;

    const v0, 0x7f0a0796

    invoke-virtual {p1, v0}, Landroidx/preference/q;->c(I)Landroid/view/View;

    move-result-object v0

    check-cast v0, Lcom/hihonor/uikit/hwseekbar/widget/HwSeekBar;

    iput-object v0, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mSeekBar:Lcom/hihonor/uikit/hwseekbar/widget/HwSeekBar;

    const v0, 0x7f0a0448

    invoke-virtual {p1, v0}, Landroidx/preference/q;->c(I)Landroid/view/View;

    move-result-object v0

    iput-object v0, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mDivider:Landroid/view/View;

    const/4 v0, 0x1

    iput-boolean v0, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mUpdating:Z

    iget-object v0, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mSwitch:Lcom/hihonor/uikit/phone/hwswitch/widget/HwSwitch;

    if-eqz v0, :cond_5c

    const/4 v1, 0x0

    invoke-virtual {v0, v1}, Landroid/widget/Switch;->setOnCheckedChangeListener(Landroid/widget/CompoundButton$OnCheckedChangeListener;)V

    iget-boolean v1, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mEnabled:Z

    invoke-virtual {v0, v1}, Lcom/hihonor/uikit/hwswitch/widget/HwSwitch;->setChecked(Z)V

    invoke-virtual {v0, p0}, Landroid/widget/Switch;->setOnCheckedChangeListener(Landroid/widget/CompoundButton$OnCheckedChangeListener;)V

    :cond_5c
    iget-object v0, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mSeekBar:Lcom/hihonor/uikit/hwseekbar/widget/HwSeekBar;

    if-eqz v0, :cond_78

    const/4 v1, 0x0

    invoke-virtual {v0, v1}, Landroid/widget/SeekBar;->setMin(I)V

    const/16 v2, 0x1f4

    invoke-virtual {v0, v2}, Landroid/widget/SeekBar;->setMax(I)V

    invoke-virtual {v0, v1}, Lcom/hihonor/uikit/hwseekbar/widget/HwSeekBar;->setNeedVibrate(Z)V

    iget v1, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mFloorMb:I

    invoke-virtual {v0, v1}, Lcom/hihonor/uikit/hwseekbar/widget/HwSeekBar;->setProgress(I)V

    invoke-virtual {v0, p0}, Lcom/hihonor/uikit/hwseekbar/widget/HwSeekBar;->setOnSeekBarChangeListener(Lcom/hihonor/uikit/hwseekbar/widget/HwSeekBar$i;)V

    :cond_78
    const/4 v0, 0x0

    iput-boolean v0, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mUpdating:Z

    iget-boolean v0, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mEnabled:Z

    invoke-direct {p0, v0}, Lcom/android/settings/dada/KenasSpiritStaffPreference;->updateSliderVisibility(Z)V

    return-void
.end method

.method public onCheckedChanged(Landroid/widget/CompoundButton;Z)V
    .registers 5

    iget-boolean v0, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mUpdating:Z

    if-eqz v0, :cond_5

    return-void

    :cond_5
    iput-boolean p2, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mEnabled:Z

    if-eqz p2, :cond_c

    const-string v0, "1"

    goto :goto_e

    :cond_c
    const-string v0, "0"

    :goto_e
    const-string v1, "persist.sys.dada.disable_mem_killer"

    invoke-static {v1, v0}, Landroid/os/SystemProperties;->set(Ljava/lang/String;Ljava/lang/String;)V

    const-string v0, "persist.sys.dada.mem_killer_floor_mb"

    iget v1, p0, Lcom/android/settings/dada/KenasSpiritStaffPreference;->mFloorMb:I

    invoke-static {v1}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    move-result-object v1

    invoke-static {v0, v1}, Landroid/os/SystemProperties;->set(Ljava/lang/String;Ljava/lang/String;)V

    invoke-direct {p0, p2}, Lcom/android/settings/dada/KenasSpiritStaffPreference;->updateSliderVisibility(Z)V

    invoke-direct {p0}, Lcom/android/settings/dada/KenasSpiritStaffPreference;->updateSummaryText()V

    return-void
.end method
