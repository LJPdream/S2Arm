// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 S2Arm contributors
package org.s2arm.android;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;

/**
 * 界面样式的一处来源，取值逐项对应 iOS 的 shell/Sources/ShellUI/ShellStyle.swift
 * （ShellPalette / ShellButtonStyle / ChipButtonStyle / shellCard / SectionHeading / ShellType）。
 * 安卓这边只把同一套取值落成系统控件的样式，不另起一套颜色；库页、对话框、游戏内浮层都从这里取。
 * 都只改样式、不改行为：控件由调用方照旧 new 出来、照旧 setText，这里接手外观。
 * 尺寸单位：字号 sp、其余 dp（同 iOS 的点数）。
 */
final class ShellStyle {
    /** ShellPalette.background：页面底色。 */
    static final int BACKGROUND = 0xFF0E0E0F;
    /** ShellPalette.surface：卡片 / 面板底色。 */
    static final int SURFACE = 0xFF1A1A1C;
    /** ShellPalette.cream：分节小标题的字色。 */
    static final int CREAM = 0xFFFFF0D6;
    /** 分节小标题按 iOS 的 cream.opacity(0.72)。 */
    static final int CREAM_SECTION = 0xB8FFF0D6;
    /** ShellPalette.muted：说明小字。 */
    static final int MUTED = 0xFF91949B;
    /** ShellPalette.ready：能玩 / 选中。 */
    static final int READY = 0xFF40D678;
    /** ShellPalette.attention：需要玩家处理。 */
    static final int ATTENTION = 0xFFFFC73D;
    /** ShellPalette.hairline：行间与卡片四周的细线（白 8%）。 */
    static final int HAIRLINE = 0x14FFFFFF;
    /** 正文与按钮字（iOS 的 white.opacity(0.92)）。 */
    static final int TEXT = 0xEBFFFFFF;
    /** 次要文字（白 60%）。 */
    static final int TEXT_SECONDARY = 0x99FFFFFF;

    private ShellStyle() {}

    static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /** 侧边面板：不透明底色（盖住下面透出来的顶栏圆钮）+ 投影；自己吃掉点按，
     *  否则点在面板空白处会漏到底下的遮罩（把面板收了）或顶栏圆钮（换到另一节）。 */
    static void panel(View view) {
        Context context = view.getContext();
        view.setBackgroundColor(BACKGROUND);
        view.setElevation(dp(context, 8));
        view.setClickable(true);
    }

    /** 卡片（shellCard）：surface 底、圆角 16、1px hairline 描边、四周 18。 */
    static void card(View view) {
        Context context = view.getContext();
        view.setBackground(fill(SURFACE, dp(context, 16), HAIRLINE, 1));
        int pad = dp(context, 18);
        view.setPadding(pad, pad, pad, pad);
    }

    /** 盖在页面正中的浮层（导入过场之类）：surface 底、圆角 16、hairline 描边、四周 20、投影。 */
    static void sheet(View view) {
        Context context = view.getContext();
        view.setBackground(fill(SURFACE, dp(context, 16), HAIRLINE, 1));
        int pad = dp(context, 20);
        view.setPadding(pad, pad, pad, pad);
        view.setElevation(dp(context, 12));
    }

    /** 竖排卡片里各项之间的间隔：LinearLayout 的分隔线（透明、高 8），不逐项设外边距。 */
    static void spacing(LinearLayout column) {
        GradientDrawable gap = new GradientDrawable();
        gap.setColor(0x00000000);
        gap.setSize(1, dp(column.getContext(), 8));
        column.setDividerDrawable(gap);
        column.setShowDividers(LinearLayout.SHOW_DIVIDER_MIDDLE);
    }

    /** 设置里的按钮（ShellButtonStyle）：白 5.5% 底、圆角 9、白 10% 描边、最小高 44、14sp 粗体、白 92%。 */
    static void button(Button button) {
        Context context = button.getContext();
        int radius = dp(context, 9);
        button.setAllCaps(false);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        button.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        button.setTextColor(TEXT);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(dp(context, 44));
        button.setPadding(dp(context, 14), 0, dp(context, 14), 0);
        button.setStateListAnimator(null);   // 系统按钮默认的按压上浮在深色卡片里像坏掉
        button.setBackground(fill(0x0EFFFFFF, radius, 0x1AFFFFFF, 1));
        button.setForeground(ripple(radius));
    }

    /** 顶栏那种胶囊钮（ChipButtonStyle）：黑 50% 底、圆角 22、白 14% 描边、最小高 44、13sp 粗体、白。 */
    static void chip(Button chip) {
        Context context = chip.getContext();
        int radius = dp(context, 22);
        chip.setAllCaps(false);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        chip.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        chip.setTextColor(0xFFFFFFFF);
        chip.setGravity(Gravity.CENTER);
        chip.setMinHeight(dp(context, 44));
        chip.setMinWidth(dp(context, 44));
        chip.setPadding(dp(context, 14), 0, dp(context, 14), 0);
        chip.setStateListAnimator(null);
        chip.setBackground(fill(0x80000000, radius, 0x24FFFFFF, 1));
        chip.setForeground(ripple(radius));
    }

    /** 勾选 / 单选控件：选中用 ready 绿，没选用白 40%；文字 15sp 白 92%，行高至少 44。 */
    static void toggle(CompoundButton view) {
        Context context = view.getContext();
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        view.setTextColor(TEXT);
        view.setMinHeight(dp(context, 44));
        view.setButtonTintList(new ColorStateList(
            new int[][] {new int[] {android.R.attr.state_checked}, new int[0]},
            new int[] {READY, 0x66FFFFFF}));
    }

    /** 页面标题（ShellType.pageTitle）：26sp、粗体、白。 */
    static void pageTitle(TextView view) {
        text(view, 26, Typeface.BOLD, TEXT);
        view.setLetterSpacing(-0.02f);
    }

    /** 分节小标题（SectionHeading）：全大写、11.5sp、粗体、字距 1.6、cream 72%。 */
    static void sectionHeading(TextView view) {
        text(view, 11.5f, Typeface.BOLD, CREAM_SECTION);
        view.setLetterSpacing(0.14f);   // iOS tracking 1.6 / 字号 11.5
        CharSequence current = view.getText();
        if (current != null) view.setText(current.toString().toUpperCase(Locale.getDefault()));
    }

    /** 设置项的标题行（ShellType.settingLabel）：15sp、白 92%。 */
    static void label(TextView view) {
        text(view, 15, Typeface.NORMAL, TEXT);
    }

    /** 说明小字（ShellType.note）：12.5sp、muted。 */
    static void note(TextView view) {
        text(view, 12.5f, Typeface.NORMAL, MUTED);
    }

    /** 游戏内浮层（盖在游戏画面上；iOS 游戏内提示条 dprompt.m 的底是深色材质 + 圆角 16）：
     *  黑 80% 底、圆角 16、1 dp 白 14% 描边（描边同顶栏胶囊 ChipButtonStyle，底下是亮画面时也分得出边）。内边距由调用方按各自那条的大小给。 */
    static void overlay(View view) {
        Context context = view.getContext();
        view.setBackground(fill(0xCC000000, dp(context, 16), 0x24FFFFFF, dp(context, 1)));
    }

    /** 游戏内浮层里的一行字（iOS 提示条正文 14sp）：白 92%。 */
    static void overlayText(TextView view) {
        text(view, 14, Typeface.NORMAL, TEXT);
    }

    /** 游戏内的小胶囊（帧率那一行；iOS hud.m 简版性能浮层是圆角 9 的小胶囊）：
     *  黑 69% 底、圆角 9、1 dp 白 14% 描边。iOS 那条用黑 55%；安卓这条压在画面正中上方、底下常是亮的天，留原来更深的黑 69% 才读得清。 */
    static void overlayPill(View view) {
        Context context = view.getContext();
        view.setBackground(fill(0xB0000000, dp(context, 9), 0x24FFFFFF, dp(context, 1)));
    }

    private static void text(TextView view, float sp, int style, int color) {
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTypeface(Typeface.create(Typeface.DEFAULT, style));
        view.setTextColor(color);
    }

    /** 纯色圆角块，可带描边；radius / stroke 传 0 表示不要。 */
    private static GradientDrawable fill(int color, int radius, int strokeColor, int stroke) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        if (radius > 0) shape.setCornerRadius(radius);
        if (stroke > 0) shape.setStroke(stroke, strokeColor);
        return shape;
    }

    /** 按下时的一圈水波（白 12%），形状跟着 mask 走。 */
    private static RippleDrawable ripple(int radius) {
        return new RippleDrawable(ColorStateList.valueOf(0x1FFFFFFF), null, fill(0xFFFFFFFF, radius, 0, 0));
    }
}
