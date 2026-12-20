.class Lcom/android/settings/dada/EdgeSound$1;
.super Ljava/lang/Object;
.source "EdgeSound.java"

# interfaces
.implements Landroid/media/SoundPool$OnLoadCompleteListener;


# direct methods
.method public constructor <init>()V
    .registers 1

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public onLoadComplete(Landroid/media/SoundPool;II)V
    .registers 4
    .param p1, "pool"    # Landroid/media/SoundPool;
    .param p2, "sampleId"    # I
    .param p3, "status"    # I

    invoke-static {p1, p2, p3}, Lcom/android/settings/dada/EdgeSound;->onLoadComplete(Landroid/media/SoundPool;II)V

    return-void
.end method
