package com.nomoney.app;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** 本机材料夹覆盖页：拍照/选图归档到应用私有目录，只在本机，不联网不上传。 */
public class MaterialsScreen {
    private final MainActivity act;
    public final ScrollView view;
    private final LinearLayout box;
    private LinearLayout listBox;

    public MaterialsScreen(MainActivity a) {
        act = a;
        view = new ScrollView(a);
        view.setBackgroundColor(Ui.PAPER);
        view.setFillViewport(true);
        box = Ui.column(a);
        box.setPadding(Ui.dp(a, 14), Ui.dp(a, 12), Ui.dp(a, 14), Ui.dp(a, 32));
        view.addView(box);
        build();
    }

    private void build() {
        TextView back = Ui.button(act, "← 返回工具", 3);
        back.setOnClickListener(v -> act.closeOverlay());
        box.addView(back);
        box.addView(Ui.space(act, 4));
        box.addView(Ui.text(act, "我的材料夹", 22, Ui.INK, true));
        box.addView(Ui.text(act, "证件、合同、工资条、回执拍照存这里，办事时不用翻相册。只存在本机 App 私有目录：不上传、不自动分享；卸载 App 会清除；换机备份不包含照片，请自行另存。", 12f, Ui.TEXT_2, false));
        box.addView(Ui.space(act, 10));
        LinearLayout actions = Ui.row(act);
        TextView photo = Ui.button(act, "📷 拍照添加", 0);
        photo.setOnClickListener(v -> takePhoto());
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        plp.rightMargin = Ui.dp(act, 7);
        actions.addView(photo, plp);
        TextView pick = Ui.button(act, "🖼 从相册选择", 1);
        pick.setOnClickListener(v -> pickPhoto());
        actions.addView(pick, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        box.addView(actions);
        box.addView(Ui.text(act, "建议只拍必要页面，拍完核对清晰度；涉及身份证号的图片不要发给陌生人或收费代办。", 10.5f, Ui.TEXT_3, false), lpTop(7));
        box.addView(Ui.space(act, 12));
        listBox = Ui.column(act);
        box.addView(listBox);
        refreshList();
    }

    private void takePhoto() {
        try {
            File tmp = MaterialsStore.tempCapture(act);
            Uri uri = LocalFileProvider.uri("materials", tmp.getName());
            Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            i.putExtra(MediaStore.EXTRA_OUTPUT, uri);
            i.setClipData(android.content.ClipData.newRawUri("photo", uri));
            i.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            if (i.resolveActivity(act.getPackageManager()) == null) {
                Toast.makeText(act, "这台手机没有相机应用，请用「从相册选择」", Toast.LENGTH_LONG).show();
                return;
            }
            act.materialsScreen = this;
            act.startActivityForResult(i, MainActivity.REQ_TAKE_PHOTO);
        } catch (Exception e) {
            Toast.makeText(act, "打开相机失败：" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void pickPhoto() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            act.materialsScreen = this;
            act.startActivityForResult(i, MainActivity.REQ_PICK_PHOTO);
        } catch (Exception e) {
            Toast.makeText(act, "打开相册失败：" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == MainActivity.REQ_TAKE_PHOTO) {
            File f = MaterialsStore.commitCapture(act);
            if (f != null) Toast.makeText(act, "已存进材料夹", Toast.LENGTH_SHORT).show();
            else Toast.makeText(act, "没有拍到照片", Toast.LENGTH_SHORT).show();
            refreshList();
        } else if (requestCode == MainActivity.REQ_PICK_PHOTO) {
            if (resultCode == android.app.Activity.RESULT_OK && data != null && data.getData() != null) {
                try {
                    File f = MaterialsStore.importUri(act, data.getData());
                    Toast.makeText(act, "已存进材料夹：" + f.getName(), Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Toast.makeText(act, "导入失败：" + e.getMessage(), Toast.LENGTH_LONG).show();
                }
                refreshList();
            }
        }
    }

    private void refreshList() {
        listBox.removeAllViews();
        List<File> files = MaterialsStore.list(act);
        if (files.isEmpty()) {
            LinearLayout empty = Ui.card(act, Ui.CARD_SOFT, Ui.BORDER);
            empty.addView(Ui.text(act, "材料夹还是空的", 15, Ui.INK, true));
            empty.addView(Ui.text(act, "办入职、签合同、交补贴时，把要带的证件和回执拍下来，出门前对照清单检查一遍。", 12f, Ui.TEXT_2, false), lpTop(4));
            listBox.addView(empty);
            return;
        }
        listBox.addView(Ui.kicker(act, "已存 " + files.size() + " 张 · 只在本机"));
        listBox.addView(Ui.space(act, 6));
        for (final File f : files) {
            LinearLayout card = Ui.card(act);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            ImageView thumb = new ImageView(act);
            thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            thumb.setBackground(Ui.round(Ui.CARD_SOFT, Ui.BORDER, 9, act));
            Bitmap bmp = decodeThumb(f, 220);
            if (bmp != null) thumb.setImageBitmap(bmp);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(Ui.dp(act, 66), Ui.dp(act, 66));
            tlp.rightMargin = Ui.dp(act, 10);
            card.addView(thumb, tlp);
            LinearLayout copy = Ui.column(act);
            copy.addView(Ui.text(act, f.getName(), 12.5f, Ui.INK, true));
            String date = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA).format(new Date(f.lastModified()));
            copy.addView(Ui.text(act, date + " · " + Math.max(1, f.length() / 1024) + " KB", 10.5f, Ui.TEXT_3, false));
            LinearLayout row = Ui.row(act);
            TextView viewBtn = Ui.button(act, "查看", 1);
            viewBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            viewBtn.setMinHeight(Ui.dp(act, 32));
            viewBtn.setPadding(Ui.dp(act, 9), Ui.dp(act, 4), Ui.dp(act, 9), Ui.dp(act, 4));
            viewBtn.setOnClickListener(v -> showPreview(f));
            LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            vlp.rightMargin = Ui.dp(act, 4);
            row.addView(viewBtn, vlp);
            TextView shareBtn = Ui.button(act, "分享", 1);
            shareBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            shareBtn.setMinHeight(Ui.dp(act, 32));
            shareBtn.setPadding(Ui.dp(act, 9), Ui.dp(act, 4), Ui.dp(act, 9), Ui.dp(act, 4));
            shareBtn.setOnClickListener(v -> shareFile(f));
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.rightMargin = Ui.dp(act, 4);
            row.addView(shareBtn, slp);
            TextView del = Ui.button(act, "删除", 3);
            del.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            del.setOnClickListener(v -> new android.app.AlertDialog.Builder(act).setTitle("删除这张材料？").setMessage("只从本机材料夹删除，不影响相册里的原图。")
                    .setPositiveButton("删除", (d, w) -> { MaterialsStore.delete(act, f); refreshList(); })
                    .setNegativeButton("取消", null).show());
            row.addView(del);
            copy.addView(row, lpTop(3));
            card.addView(copy, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            listBox.addView(card, lpBottom(8));
        }
    }

    private Bitmap decodeThumb(File f, int maxPx) {
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(f.getAbsolutePath(), o);
            int sample = 1;
            while (o.outWidth / (sample * 2) > maxPx && o.outHeight / (sample * 2) > maxPx) sample *= 2;
            BitmapFactory.Options o2 = new BitmapFactory.Options();
            o2.inSampleSize = sample;
            return BitmapFactory.decodeFile(f.getAbsolutePath(), o2);
        } catch (Exception e) { return null; }
    }

    private void showPreview(File f) {
        Bitmap bmp = decodeThumb(f, 1440);
        if (bmp == null) { Toast.makeText(act, "图片打不开", Toast.LENGTH_SHORT).show(); return; }
        ImageView iv = new ImageView(act);
        iv.setAdjustViewBounds(true);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setImageBitmap(bmp);
        ScrollView sv = new ScrollView(act);
        sv.setBackgroundColor(android.graphics.Color.parseColor("#14110d"));
        sv.addView(iv, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        new android.app.AlertDialog.Builder(act).setTitle(f.getName()).setView(sv).setPositiveButton("关闭", null).show();
    }

    private void shareFile(File f) {
        try {
            Uri uri = LocalFileProvider.uri("materials", f.getName());
            Intent i = new Intent(Intent.ACTION_SEND);
            String mime = f.getName().endsWith(".png") ? "image/png" : (f.getName().endsWith(".webp") ? "image/webp" : "image/jpeg");
            i.setType(mime);
            i.putExtra(Intent.EXTRA_STREAM, uri);
            i.setClipData(android.content.ClipData.newRawUri("材料", uri));
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            act.startActivity(Intent.createChooser(i, "分享材料"));
        } catch (Exception e) {
            Toast.makeText(act, "无法分享：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private LinearLayout.LayoutParams lpTop(float dp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(act, dp);
        return lp;
    }

    private LinearLayout.LayoutParams lpBottom(float dp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(act, dp);
        return lp;
    }
}
