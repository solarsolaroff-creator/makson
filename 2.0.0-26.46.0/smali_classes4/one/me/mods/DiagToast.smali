.class public final Lone/me/mods/DiagToast;
.super Ljava/lang/Object;
.source "DiagToast.java"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final a:Landroid/content/Context;
.field private final b:Ljava/lang/String;


# direct methods
.method public constructor <init>(Landroid/content/Context;Ljava/lang/String;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lone/me/mods/DiagToast;->a:Landroid/content/Context;
    iput-object p2, p0, Lone/me/mods/DiagToast;->b:Ljava/lang/String;
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 3

    iget-object v0, p0, Lone/me/mods/DiagToast;->a:Landroid/content/Context;

    iget-object v1, p0, Lone/me/mods/DiagToast;->b:Ljava/lang/String;
    check-cast v1, Ljava/lang/CharSequence;

    const/4 v2, 0x1

    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;
    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V
    return-void
.end method
