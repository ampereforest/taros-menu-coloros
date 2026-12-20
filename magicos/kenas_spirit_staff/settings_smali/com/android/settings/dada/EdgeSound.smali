.class public final Lcom/android/settings/dada/EdgeSound;
.super Ljava/lang/Object;
.source "EdgeSound.java"


# static fields
.field private static final TAG:Ljava/lang/String; = "EdgeSound"

.field private static sPool:Landroid/media/SoundPool;

.field private static sId:I

.field private static sFis:Ljava/io/FileInputStream;

.field private static sPending:Z

.field private static sLastMs:J


# direct methods
.method static constructor <clinit>()V
    .registers 0

    return-void
.end method

.method public static declared-synchronized play(Landroid/view/View;)V
    .registers 10
    .param p0, "view"    # Landroid/view/View;

    :try_start_0
    if-eqz p0, :done

    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v0

    if-eqz v0, :done

    const-string v1, "audio"

    invoke-virtual {v0, v1}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/media/AudioManager;

    if-eqz v0, :done

    invoke-virtual {v0}, Landroid/media/AudioManager;->getRingerMode()I

    move-result v0

    const/4 v1, 0x2

    if-ne v0, v1, :done

    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    move-result-wide v0

    sget-wide v2, Lcom/android/settings/dada/EdgeSound;->sLastMs:J

    sub-long v2, v0, v2

    const-wide/16 v4, 0xa0

    cmp-long v2, v2, v4

    if-ltz v2, :done

    sput-wide v0, Lcom/android/settings/dada/EdgeSound;->sLastMs:J

    sget-object v1, Lcom/android/settings/dada/EdgeSound;->sPool:Landroid/media/SoundPool;

    if-nez v1, :has_pool

    new-instance v1, Landroid/media/AudioAttributes$Builder;

    invoke-direct {v1}, Landroid/media/AudioAttributes$Builder;-><init>()V

    const/16 v2, 0xd

    invoke-virtual {v1, v2}, Landroid/media/AudioAttributes$Builder;->setUsage(I)Landroid/media/AudioAttributes$Builder;

    const/4 v2, 0x4

    invoke-virtual {v1, v2}, Landroid/media/AudioAttributes$Builder;->setContentType(I)Landroid/media/AudioAttributes$Builder;

    const/16 v2, 0x800

    invoke-virtual {v1, v2}, Landroid/media/AudioAttributes$Builder;->setFlags(I)Landroid/media/AudioAttributes$Builder;

    invoke-virtual {v1}, Landroid/media/AudioAttributes$Builder;->build()Landroid/media/AudioAttributes;

    move-result-object v1

    new-instance v2, Landroid/media/SoundPool$Builder;

    invoke-direct {v2}, Landroid/media/SoundPool$Builder;-><init>()V

    const/4 v3, 0x1

    invoke-virtual {v2, v3}, Landroid/media/SoundPool$Builder;->setMaxStreams(I)Landroid/media/SoundPool$Builder;

    invoke-virtual {v2, v1}, Landroid/media/SoundPool$Builder;->setAudioAttributes(Landroid/media/AudioAttributes;)Landroid/media/SoundPool$Builder;

    invoke-virtual {v2}, Landroid/media/SoundPool$Builder;->build()Landroid/media/SoundPool;

    move-result-object v1

    sput-object v1, Lcom/android/settings/dada/EdgeSound;->sPool:Landroid/media/SoundPool;

    new-instance v2, Lcom/android/settings/dada/EdgeSound$1;

    invoke-direct {v2}, Lcom/android/settings/dada/EdgeSound$1;-><init>()V

    invoke-virtual {v1, v2}, Landroid/media/SoundPool;->setOnLoadCompleteListener(Landroid/media/SoundPool$OnLoadCompleteListener;)V

    :has_pool
    sget v1, Lcom/android/settings/dada/EdgeSound;->sId:I

    if-nez v1, :maybe_play

    new-instance v1, Ljava/io/FileInputStream;

    const-string v2, "/system/media/audio/ui/Dada_Slider_Edge.ogg"

    invoke-direct {v1, v2}, Ljava/io/FileInputStream;-><init>(Ljava/lang/String;)V

    sput-object v1, Lcom/android/settings/dada/EdgeSound;->sFis:Ljava/io/FileInputStream;

    sget-object v2, Lcom/android/settings/dada/EdgeSound;->sPool:Landroid/media/SoundPool;

    invoke-virtual {v1}, Ljava/io/FileInputStream;->getFD()Ljava/io/FileDescriptor;

    move-result-object v3

    const-wide/16 v4, 0x0

    const-wide/16 v6, 0x1990

    const/4 v8, 0x1

    invoke-virtual/range {v2 .. v8}, Landroid/media/SoundPool;->load(Ljava/io/FileDescriptor;JJI)I

    move-result v1

    sput v1, Lcom/android/settings/dada/EdgeSound;->sId:I

    const/4 v2, 0x1

    sput-boolean v2, Lcom/android/settings/dada/EdgeSound;->sPending:Z

    const-string v2, "EdgeSound"

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    const-string v4, "load Dada_Slider_Edge id="

    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    invoke-static {v2, v3}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    goto :done

    :maybe_play
    sget-object v1, Lcom/android/settings/dada/EdgeSound;->sPool:Landroid/media/SoundPool;

    sget v2, Lcom/android/settings/dada/EdgeSound;->sId:I

    if-lez v2, :done

    invoke-static {v1, v2}, Lcom/android/settings/dada/EdgeSound;->playNow(Landroid/media/SoundPool;I)V

    :done
    return-void
    :try_end_0
    .catch Ljava/lang/Throwable; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    move-exception v0

    return-void
.end method

.method public static declared-synchronized onLoadComplete(Landroid/media/SoundPool;II)V
    .registers 4
    .param p0, "pool"    # Landroid/media/SoundPool;
    .param p1, "sampleId"    # I
    .param p2, "status"    # I

    if-nez p2, :done

    sget-boolean v0, Lcom/android/settings/dada/EdgeSound;->sPending:Z

    if-eqz v0, :done

    sget v0, Lcom/android/settings/dada/EdgeSound;->sId:I

    if-ne v0, p1, :done

    const/4 v0, 0x0

    sput-boolean v0, Lcom/android/settings/dada/EdgeSound;->sPending:Z

    invoke-static {p0, p1}, Lcom/android/settings/dada/EdgeSound;->playNow(Landroid/media/SoundPool;I)V

    :done
    return-void
.end method

.method private static declared-synchronized playNow(Landroid/media/SoundPool;I)V
    .registers 9
    .param p0, "pool"    # Landroid/media/SoundPool;
    .param p1, "sampleId"    # I

    move-object v0, p0

    move v1, p1

    const/high16 v2, 0x3f800000    # 1.0f

    move v3, v2

    const/4 v4, 0x0

    const/4 v5, 0x0

    const/high16 v6, 0x3f800000    # 1.0f

    invoke-virtual/range {v0 .. v6}, Landroid/media/SoundPool;->play(IFFIIF)I

    move-result v0

    const-string v1, "EdgeSound"

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    const-string v3, "play sample="

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string v3, " stream="

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-static {v1, v2}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    return-void
.end method
