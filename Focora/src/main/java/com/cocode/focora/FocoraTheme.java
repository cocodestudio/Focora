package com.cocode.focora;

import android.graphics.Typeface;

public final class FocoraTheme {
    private final int overlayColor;
    private final int spotlightBorderColor;
    private final float spotlightBorderWidth;
    private final float spotlightPaddingDp;
    private final int tooltipBackgroundColor;
    private final float tooltipCornerRadiusDp;
    private final float tooltipElevationDp;
    private final int tooltipMaxWidthDp;
    private final int tooltipBorderColor;
    private final float tooltipBorderWidthDp;
    private final int tooltipPaddingHorizontalDp;
    private final int tooltipPaddingVerticalDp;
    private final int titleTextAppearanceRes;
    private final int titleTextColor;
    private final float titleTextSizeSp;
    private final int descTextAppearanceRes;
    private final int descTextColor;
    private final float descTextSizeSp;
    private final Typeface titleTypeface;
    private final Typeface descTypeface;
    private final int buttonBackgroundColor;
    private final int nextButtonTextAppearanceRes;
    private final int buttonTextColor;
    private final boolean buttonTextColorSet;
    private final float nextButtonTextSizeSp;
    private final boolean nextButtonTextSizeSet;
    private final int buttonPaddingHorizontalDp;
    private final int buttonPaddingVerticalDp;
    private final float buttonMinHeightDp;
    private final float buttonCornerRadiusDp;
    private final Typeface nextButtonTypeface;
    private final String nextButtonLabel;
    private final String finishButtonLabel;
    private final boolean showSkipButton;
    private final int skipButtonTextAppearanceRes;
    private final int skipButtonTextColor;
    private final boolean skipButtonTextColorSet;
    private final float skipButtonTextSizeSp;
    private final boolean skipButtonTextSizeSet;
    private final int skipButtonBackgroundColor;
    private final int skipButtonBorderColor;
    private final float skipButtonBorderWidthDp;
    private final float skipButtonCornerRadiusDp;
    private final Typeface skipButtonTypeface;
    private final String skipButtonLabel;
    private final boolean showArrow;
    private final int arrowColor;
    private final float arrowSizeDp;
    private final boolean showStepIndicator;
    private final StepIndicatorStyle stepIndicatorStyle;
    private final String stepIndicatorTextFormat;
    private final int stepIndicatorTextAppearanceRes;
    private final int stepIndicatorActiveColor;
    private final int stepIndicatorInactiveColor;
    private final float stepIndicatorSizeDp;
    private final boolean respectReducedMotion;
    private final boolean pulseRingsEnabled;
    private final int pulseRingColor;
    private final float pulseRingMaxRadiusDp;

    private FocoraTheme(Builder b) {
        this.overlayColor = b.overlayColor;
        this.spotlightBorderColor = b.spotlightBorderColor;
        this.spotlightBorderWidth = b.spotlightBorderWidth;
        this.spotlightPaddingDp = b.spotlightPaddingDp;
        this.tooltipBackgroundColor = b.tooltipBackgroundColor;
        this.tooltipCornerRadiusDp = b.tooltipCornerRadiusDp;
        this.tooltipElevationDp = b.tooltipElevationDp;
        this.tooltipMaxWidthDp = b.tooltipMaxWidthDp;
        this.tooltipBorderColor = b.tooltipBorderColor;
        this.tooltipBorderWidthDp = b.tooltipBorderWidthDp;
        this.tooltipPaddingHorizontalDp = b.tooltipPaddingHorizontalDp;
        this.tooltipPaddingVerticalDp = b.tooltipPaddingVerticalDp;
        this.titleTextAppearanceRes = b.titleTextAppearanceRes;
        this.titleTextColor = b.titleTextColor;
        this.titleTextSizeSp = b.titleTextSizeSp;
        this.descTextAppearanceRes = b.descTextAppearanceRes;
        this.descTextColor = b.descTextColor;
        this.descTextSizeSp = b.descTextSizeSp;
        this.titleTypeface = b.titleTypeface;
        this.descTypeface = b.descTypeface;
        this.buttonBackgroundColor = b.buttonBackgroundColor;
        this.nextButtonTextAppearanceRes = b.nextButtonTextAppearanceRes;
        this.buttonTextColor = b.buttonTextColor;
        this.buttonTextColorSet = b.buttonTextColorSet;
        this.nextButtonTextSizeSp = b.nextButtonTextSizeSp;
        this.nextButtonTextSizeSet = b.nextButtonTextSizeSet;
        this.buttonPaddingHorizontalDp = b.buttonPaddingHorizontalDp;
        this.buttonPaddingVerticalDp = b.buttonPaddingVerticalDp;
        this.buttonMinHeightDp = b.buttonMinHeightDp;
        this.buttonCornerRadiusDp = b.buttonCornerRadiusDp;
        this.nextButtonTypeface = b.nextButtonTypeface;
        this.nextButtonLabel = b.nextButtonLabel;
        this.finishButtonLabel = b.finishButtonLabel;
        this.showSkipButton = b.showSkipButton;
        this.skipButtonTextAppearanceRes = b.skipButtonTextAppearanceRes;
        this.skipButtonTextColor = b.skipButtonTextColor;
        this.skipButtonTextColorSet = b.skipButtonTextColorSet;
        this.skipButtonTextSizeSp = b.skipButtonTextSizeSp;
        this.skipButtonTextSizeSet = b.skipButtonTextSizeSet;
        this.skipButtonBackgroundColor = b.skipButtonBackgroundColor;
        this.skipButtonBorderColor = b.skipButtonBorderColor;
        this.skipButtonBorderWidthDp = b.skipButtonBorderWidthDp;
        this.skipButtonCornerRadiusDp = b.skipButtonCornerRadiusDp;
        this.skipButtonTypeface = b.skipButtonTypeface;
        this.skipButtonLabel = b.skipButtonLabel;
        this.showArrow = b.showArrow;
        this.arrowColor = b.arrowColor;
        this.arrowSizeDp = b.arrowSizeDp;
        this.showStepIndicator = b.showStepIndicator;
        this.stepIndicatorStyle = b.stepIndicatorStyle;
        this.stepIndicatorTextFormat = b.stepIndicatorTextFormat;
        this.stepIndicatorTextAppearanceRes = b.stepIndicatorTextAppearanceRes;
        this.stepIndicatorActiveColor = b.stepIndicatorActiveColor;
        this.stepIndicatorInactiveColor = b.stepIndicatorInactiveColor;
        this.stepIndicatorSizeDp = b.stepIndicatorSizeDp;
        this.respectReducedMotion = b.respectReducedMotion;
        this.pulseRingsEnabled = b.pulseRingsEnabled;
        this.pulseRingColor = b.pulseRingColor != 0 ? b.pulseRingColor : (b.spotlightBorderColor != 0 ? b.spotlightBorderColor : 0x78FFFFFF);
        this.pulseRingMaxRadiusDp = b.pulseRingMaxRadiusDp;
    }

    public int getOverlayColor() { return overlayColor; }
    public int getSpotlightBorderColor() { return spotlightBorderColor; }
    public float getSpotlightBorderWidth() { return spotlightBorderWidth; }
    public float getSpotlightPaddingDp() { return spotlightPaddingDp; }
    public int getTooltipBackgroundColor() { return tooltipBackgroundColor; }
    public float getTooltipCornerRadiusDp() { return tooltipCornerRadiusDp; }
    public float getTooltipElevationDp() { return tooltipElevationDp; }
    public int getTooltipMaxWidthDp() { return tooltipMaxWidthDp; }
    public int getTooltipBorderColor() { return tooltipBorderColor; }
    public float getTooltipBorderWidthDp() { return tooltipBorderWidthDp; }
    public int getTooltipPaddingHorizontalDp() { return tooltipPaddingHorizontalDp; }
    public int getTooltipPaddingVerticalDp() { return tooltipPaddingVerticalDp; }
    public int getTitleTextAppearanceRes() { return titleTextAppearanceRes; }
    public int getTitleTextColor() { return titleTextColor; }
    public float getTitleTextSizeSp() { return titleTextSizeSp; }
    public int getDescTextAppearanceRes() { return descTextAppearanceRes; }
    public int getDescTextColor() { return descTextColor; }
    public float getDescTextSizeSp() { return descTextSizeSp; }
    public Typeface getTitleTypeface() { return titleTypeface; }
    public Typeface getDescTypeface() { return descTypeface; }
    public int getButtonBackgroundColor() { return buttonBackgroundColor; }
    public int getNextButtonTextAppearanceRes() { return nextButtonTextAppearanceRes; }
    public int getButtonTextColor() { return buttonTextColor; }
    public boolean isButtonTextColorSet() { return buttonTextColorSet; }
    public float getNextButtonTextSizeSp() { return nextButtonTextSizeSp; }
    public boolean isNextButtonTextSizeSet() { return nextButtonTextSizeSet; }
    public int getButtonPaddingHorizontalDp() { return buttonPaddingHorizontalDp; }
    public int getButtonPaddingVerticalDp() { return buttonPaddingVerticalDp; }
    public float getButtonMinHeightDp() { return buttonMinHeightDp; }
    public float getButtonCornerRadiusDp() { return buttonCornerRadiusDp; }
    public Typeface getNextButtonTypeface() { return nextButtonTypeface; }
    public String getNextButtonLabel() { return nextButtonLabel; }
    public String getFinishButtonLabel() { return finishButtonLabel; }
    public boolean isShowSkipButton() { return showSkipButton; }
    public int getSkipButtonTextAppearanceRes() { return skipButtonTextAppearanceRes; }
    public int getSkipButtonTextColor() { return skipButtonTextColor; }
    public boolean isSkipButtonTextColorSet() { return skipButtonTextColorSet; }
    public float getSkipButtonTextSizeSp() { return skipButtonTextSizeSp; }
    public boolean isSkipButtonTextSizeSet() { return skipButtonTextSizeSet; }
    public int getSkipButtonBackgroundColor() { return skipButtonBackgroundColor; }
    public int getSkipButtonBorderColor() { return skipButtonBorderColor; }
    public float getSkipButtonBorderWidthDp() { return skipButtonBorderWidthDp; }
    public float getSkipButtonCornerRadiusDp() { return skipButtonCornerRadiusDp; }
    public Typeface getSkipButtonTypeface() { return skipButtonTypeface; }
    public String getSkipButtonLabel() { return skipButtonLabel; }
    public boolean isShowArrow() { return showArrow; }
    public int getArrowColor() { return arrowColor; }
    public float getArrowSizeDp() { return arrowSizeDp; }
    public boolean isShowStepIndicator() { return showStepIndicator; }
    public StepIndicatorStyle getStepIndicatorStyle() { return stepIndicatorStyle; }
    public String getStepIndicatorTextFormat() { return stepIndicatorTextFormat; }
    public int getStepIndicatorTextAppearanceRes() { return stepIndicatorTextAppearanceRes; }
    public int getStepIndicatorActiveColor() { return stepIndicatorActiveColor; }
    public int getStepIndicatorInactiveColor() { return stepIndicatorInactiveColor; }
    public float getStepIndicatorSizeDp() { return stepIndicatorSizeDp; }
    public boolean isRespectReducedMotion() { return respectReducedMotion; }
    public boolean isPulseRingsEnabled() { return pulseRingsEnabled; }
    public int getPulseRingColor() { return pulseRingColor; }
    public float getPulseRingMaxRadiusDp() { return pulseRingMaxRadiusDp; }

    public static FocoraTheme defaultLight() { return new Builder().build(); }
    public static FocoraTheme defaultDark() {
        return new Builder()
                .overlayColor(0xB4000000)
                .tooltipBackgroundColor(0xFF1E1E1E)
                .titleTextColor(0xFFFFFFFF)
                .descTextColor(0xFFAAAAAA)
                .buttonBackgroundColor(0xFFBB86FC)
                .buttonTextColor(0xFF000000)
                .build();
    }

    public static final class Builder {
        private int overlayColor = 0xCC000000;
        private int spotlightBorderColor = 0;
        private float spotlightBorderWidth = 0f;
        private float spotlightPaddingDp = 8f;
        private int tooltipBackgroundColor = 0xFFFFFFFF;
        private float tooltipCornerRadiusDp = 20f;
        private float tooltipElevationDp = 8f;
        private int tooltipMaxWidthDp = 280;
        private int tooltipBorderColor = 0;
        private float tooltipBorderWidthDp = 0f;
        private int tooltipPaddingHorizontalDp = 20;
        private int tooltipPaddingVerticalDp = 20;
        private int titleTextAppearanceRes = 0;
        private int titleTextColor = 0xFF1A1A1A;
        private float titleTextSizeSp = 16f;
        private int descTextAppearanceRes = 0;
        private int descTextColor = 0xFF666666;
        private float descTextSizeSp = 13f;
        private Typeface titleTypeface = null;
        private Typeface descTypeface = null;
        private int buttonBackgroundColor = 0xFF6200EE;
        private int nextButtonTextAppearanceRes = 0;
        private int buttonTextColor = 0xFFFFFFFF;
        private boolean buttonTextColorSet = false;
        private float nextButtonTextSizeSp = 13f;
        private boolean nextButtonTextSizeSet = false;
        private int buttonPaddingHorizontalDp = 16;
        private int buttonPaddingVerticalDp = 8;
        private float buttonMinHeightDp = 0f;
        private float buttonCornerRadiusDp = 999f;
        private Typeface nextButtonTypeface = null;
        private String nextButtonLabel = "Next";
        private String finishButtonLabel = "Got it";
        private boolean showSkipButton = true;
        private int skipButtonTextAppearanceRes = 0;
        private int skipButtonTextColor = 0;
        private boolean skipButtonTextColorSet = false;
        private float skipButtonTextSizeSp = 12f;
        private boolean skipButtonTextSizeSet = false;
        private int skipButtonBackgroundColor = 0;
        private int skipButtonBorderColor = 0;
        private float skipButtonBorderWidthDp = 0f;
        private float skipButtonCornerRadiusDp = 999f;
        private Typeface skipButtonTypeface = null;
        private String skipButtonLabel = "Skip";
        private boolean showArrow = true;
        private int arrowColor = 0;
        private float arrowSizeDp = 10f;
        private boolean showStepIndicator = true;
        private StepIndicatorStyle stepIndicatorStyle = StepIndicatorStyle.DOTS;
        private String stepIndicatorTextFormat = "%d of %d";
        private int stepIndicatorTextAppearanceRes = 0;
        private int stepIndicatorActiveColor = 0xFF6200EE;
        private int stepIndicatorInactiveColor = 0xFFCCCCCC;
        private float stepIndicatorSizeDp = 6f;
        private boolean respectReducedMotion = true;
        private boolean pulseRingsEnabled = false;
        private int pulseRingColor = 0;
        private float pulseRingMaxRadiusDp = 18f;

        public Builder overlayColor(int color) { this.overlayColor = color; return this; }
        public Builder spotlightBorder(int color, float widthPx) { this.spotlightBorderColor = color; this.spotlightBorderWidth = widthPx; return this; }
        public Builder spotlightPadding(float dp) { this.spotlightPaddingDp = dp; return this; }
        public Builder tooltipBackgroundColor(int color) { this.tooltipBackgroundColor = color; return this; }
        public Builder tooltipCornerRadius(float dp) { this.tooltipCornerRadiusDp = dp; return this; }
        public Builder tooltipElevation(float dp) { this.tooltipElevationDp = dp; return this; }
        public Builder tooltipMaxWidth(int dp) { this.tooltipMaxWidthDp = dp; return this; }
        public Builder tooltipBorder(int color, float widthDp) { this.tooltipBorderColor = color; this.tooltipBorderWidthDp = widthDp; return this; }
        public Builder tooltipPadding(int horizontalDp, int verticalDp) { this.tooltipPaddingHorizontalDp = horizontalDp; this.tooltipPaddingVerticalDp = verticalDp; return this; }
        public Builder titleTextAppearance(int resId) { this.titleTextAppearanceRes = resId; return this; }
        public Builder titleTextColor(int color) { this.titleTextColor = color; return this; }
        public Builder titleTextSize(float sp) { this.titleTextSizeSp = sp; return this; }
        public Builder descTextAppearance(int resId) { this.descTextAppearanceRes = resId; return this; }
        public Builder descTextColor(int color) { this.descTextColor = color; return this; }
        public Builder descTextSize(float sp) { this.descTextSizeSp = sp; return this; }
        public Builder titleTypeface(Typeface typeface) { this.titleTypeface = typeface; return this; }
        public Builder descTypeface(Typeface typeface) { this.descTypeface = typeface; return this; }
        public Builder buttonBackgroundColor(int color) { this.buttonBackgroundColor = color; return this; }
        public Builder nextButtonTextAppearance(int resId) { this.nextButtonTextAppearanceRes = resId; return this; }
        public Builder buttonTextColor(int color) { this.buttonTextColor = color; this.buttonTextColorSet = true; return this; }
        public Builder nextButtonTextSize(float sp) { this.nextButtonTextSizeSp = sp; this.nextButtonTextSizeSet = true; return this; }
        public Builder skipButtonTextSize(float sp) { this.skipButtonTextSizeSp = sp; this.skipButtonTextSizeSet = true; return this; }
        public Builder buttonTextSize(float sp) {
            this.nextButtonTextSizeSp = sp;
            this.nextButtonTextSizeSet = true;
            this.skipButtonTextSizeSp = sp;
            this.skipButtonTextSizeSet = true;
            return this;
        }
        public Builder buttonPadding(int horizontalDp, int verticalDp) { this.buttonPaddingHorizontalDp = horizontalDp; this.buttonPaddingVerticalDp = verticalDp; return this; }
        public Builder buttonMinHeight(float dp) { this.buttonMinHeightDp = dp; return this; }
        public Builder buttonCornerRadius(float dp) { this.buttonCornerRadiusDp = dp; return this; }
        public Builder nextButtonTypeface(Typeface typeface) { this.nextButtonTypeface = typeface; return this; }
        public Builder nextButtonLabel(String label) { this.nextButtonLabel = label; return this; }
        public Builder finishButtonLabel(String label) { this.finishButtonLabel = label; return this; }
        public Builder showSkipButton(boolean show) { this.showSkipButton = show; return this; }
        public Builder skipButtonTextAppearance(int resId) { this.skipButtonTextAppearanceRes = resId; return this; }
        public Builder skipButtonTextColor(int color) { this.skipButtonTextColor = color; this.skipButtonTextColorSet = true; return this; }
        public Builder skipButtonBackgroundColor(int color) { this.skipButtonBackgroundColor = color; return this; }
        public Builder skipButtonBorder(int color, float widthDp) { this.skipButtonBorderColor = color; this.skipButtonBorderWidthDp = widthDp; return this; }
        public Builder skipButtonCornerRadius(float dp) { this.skipButtonCornerRadiusDp = dp; return this; }
        public Builder skipButtonTypeface(Typeface typeface) { this.skipButtonTypeface = typeface; return this; }
        public Builder skipButtonLabel(String label) { this.skipButtonLabel = label; return this; }
        public Builder showArrow(boolean show) { this.showArrow = show; return this; }
        public Builder arrowColor(int color) { this.arrowColor = color; return this; }
        public Builder arrowSize(float dp) { this.arrowSizeDp = dp; return this; }
        public Builder showStepIndicator(boolean show) { this.showStepIndicator = show; return this; }
        public Builder stepIndicatorStyle(StepIndicatorStyle style) { this.stepIndicatorStyle = style; return this; }
        public Builder stepIndicatorTextFormat(String format) { this.stepIndicatorTextFormat = format; return this; }
        public Builder stepIndicatorTextAppearance(int resId) { this.stepIndicatorTextAppearanceRes = resId; return this; }
        public Builder stepIndicatorColors(int active, int inactive) { this.stepIndicatorActiveColor = active; this.stepIndicatorInactiveColor = inactive; return this; }
        public Builder stepIndicatorSize(float dp) { this.stepIndicatorSizeDp = dp; return this; }
        public Builder respectReducedMotion(boolean respect) { this.respectReducedMotion = respect; return this; }
        public Builder pulseRings(boolean enabled) { this.pulseRingsEnabled = enabled; return this; }
        public Builder pulseRingColor(int color) { this.pulseRingColor = color; return this; }
        public Builder pulseRingMaxRadius(float dp) { this.pulseRingMaxRadiusDp = dp; return this; }
        public FocoraTheme build() { return new FocoraTheme(this); }
    }
}