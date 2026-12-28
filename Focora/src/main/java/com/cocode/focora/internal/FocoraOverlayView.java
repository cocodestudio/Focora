package com.cocode.focora.internal;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Insets;
import android.graphics.RectF;
import android.os.Build;
import android.view.DisplayCutout;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.animation.AnticipateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;

import com.cocode.focora.AnimationStyle;
import com.cocode.focora.FocoraController;
import com.cocode.focora.FocoraStep;
import com.cocode.focora.FocoraTheme;
import com.cocode.focora.FocoraShape;
import com.cocode.focora.TooltipPosition;
import com.cocode.focora.utils.FocoraUtils;

public class FocoraOverlayView extends FrameLayout {
    private final RectF currentSpotlightRect = new RectF();
    private float currentCornerRadius = 0f;
    private int currentBgAlpha = 0;
    private FocoraShape currentShape = FocoraShape.ROUNDED_RECT;
    private boolean isAnimating = false;

    private final FocoraRenderer renderer = new FocoraRenderer();
    private final TooltipView builtInTooltipView;
    private View activeTooltipView;
    private final FocoraTheme theme;
    private final int totalSteps;
    private final boolean dismissOnBackPress;
    private final boolean dismissOnEscapeKey;
    private final Runnable onNext;
    private final Runnable onSkip;
    private final FocoraController controller;
    private ValueAnimator currentAnimator;
    private ValueAnimator pulseAnimator;
    private float pulseFraction = 0f;
    private boolean dismissOnTapOutside = false;
    private boolean advanceOnTargetTap = false;
    private boolean allowTargetTouch = true;
    private boolean blockingCurrentTouchGesture = false;
    private FocoraStep currentStep;

    public FocoraOverlayView(
            Context context,
            FocoraTheme theme,
            int totalSteps,
            boolean dismissOnBackPress,
            boolean dismissOnEscapeKey,
            Runnable onNext,
            Runnable onSkip,
            FocoraController controller
    ) {
        super(context);
        this.theme = theme;
        this.totalSteps = totalSteps;
        this.dismissOnBackPress = dismissOnBackPress;
        this.dismissOnEscapeKey = dismissOnEscapeKey;
        this.onNext = onNext;
        this.onSkip = onSkip;
        this.controller = controller;

        setWillNotDraw(false);
        setClickable(true);
        setFocusable(true);
        setFocusableInTouchMode(true);
        requestFocus();

        builtInTooltipView = new TooltipView(context, theme, totalSteps, this::handleNextPressed, onSkip);
        LayoutParams lp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        addView(builtInTooltipView, lp);

        activeTooltipView = builtInTooltipView;
        activeTooltipView.setAlpha(0f);
        activeTooltipView.setScaleX(0f);
        activeTooltipView.setScaleY(0f);
    }

    public void animateEntrance(FocoraStep step, int stepIndex, AnimationStyle style, Runnable onComplete) {
        isAnimating = true;
        this.currentStep = step;
        setupTooltipViewForStep(step, stepIndex);
        boolean usingBuiltIn = (activeTooltipView == builtInTooltipView);
        if (usingBuiltIn) {
            builtInTooltipView.setNextEnabled(false);
            builtInTooltipView.updateStep(step.getTitle(), step.getDescription(), stepIndex, totalSteps, stepIndex == totalSteps - 1);
        }

        post(() -> {
            if (getWidth() <= 0) return;
            RectF targetRect = calculateTargetRect(step);
            float targetRadius = calculateTargetRadius(step, targetRect);

            currentSpotlightRect.set(targetRect.centerX(), targetRect.centerY(), targetRect.centerX(), targetRect.centerY());
            currentShape = step.getShape();
            currentCornerRadius = 0f;
            currentBgAlpha = 0;

            positionTooltip(targetRect, targetRadius, true);
            runSpotlightAnimation(targetRect, targetRadius, getTargetBgAlpha(), style, () -> {
                isAnimating = false;
                if (usingBuiltIn) builtInTooltipView.setNextEnabled(true);
                startPulseAnimation();
                announceForAccessibility(step.getTitle() + ". " + step.getDescription());
                if (onComplete != null) onComplete.run();
            });
        });
    }

    public void animateTransition(FocoraStep step, int stepIndex, AnimationStyle style, Runnable onComplete) {
        isAnimating = true;
        this.currentStep = step;
        setupTooltipViewForStep(step, stepIndex);
        boolean usingBuiltIn = (activeTooltipView == builtInTooltipView);
        if (usingBuiltIn) {
            builtInTooltipView.setNextEnabled(false);
            builtInTooltipView.updateStep(step.getTitle(), step.getDescription(), stepIndex, totalSteps, stepIndex == totalSteps - 1);
        }

        post(() -> {
            if (getWidth() <= 0) return;
            RectF targetRect = calculateTargetRect(step);
            float targetRadius = calculateTargetRadius(step, targetRect);
            currentShape = step.getShape();

            positionTooltip(targetRect, targetRadius, false);
            runSpotlightAnimation(targetRect, targetRadius, getTargetBgAlpha(), style, () -> {
                isAnimating = false;
                if (usingBuiltIn) builtInTooltipView.setNextEnabled(true);
                startPulseAnimation();
                announceForAccessibility(step.getTitle() + ". " + step.getDescription());
                if (onComplete != null) onComplete.run();
            });
        });
    }

    public void animateExit(Runnable onComplete) {
        isAnimating = true;
        if (pulseAnimator != null) {
            pulseAnimator.cancel();
            pulseAnimator = null;
        }
        pulseFraction = 0f;
        RectF collapseTarget = new RectF(currentSpotlightRect.centerX(), currentSpotlightRect.centerY(), currentSpotlightRect.centerX(), currentSpotlightRect.centerY());

        activeTooltipView.animate().alpha(0f).scaleX(0.5f).scaleY(0.5f)
                .setDuration(resolveMs(300)).setInterpolator(new AnticipateInterpolator(1.0f)).start();

        runSpotlightAnimation(collapseTarget, 0f, 0, AnimationStyle.EXPAND, () -> {
            isAnimating = false;
            renderer.recycleBitmap();
            if (onComplete != null) onComplete.run();
        });
    }

    public void requestNextStep() {
        if (!isAnimating) handleNextPressed();
    }

    public void setDismissOnTapOutside(boolean dismiss) {
        this.dismissOnTapOutside = dismiss;
    }

    public void setAdvanceOnTargetTap(boolean advance) {
        this.advanceOnTargetTap = advance;
    }

    public void setAllowTargetTouch(boolean allow) {
        this.allowTargetTouch = allow;
    }

    private void startPulseAnimation() {
        if (theme.isPulseRingsEnabled() && resolveMs(1200) > 0) {
            if (pulseAnimator != null) pulseAnimator.cancel();
            pulseAnimator = ValueAnimator.ofFloat(0f, 1f);
            pulseAnimator.setDuration(resolveMs(1200));
            pulseAnimator.setRepeatCount(ValueAnimator.INFINITE);
            pulseAnimator.setRepeatMode(ValueAnimator.RESTART);
            pulseAnimator.addUpdateListener(anim -> {
                pulseFraction = (float) anim.getAnimatedValue();
                invalidate();
            });
            pulseAnimator.start();
        }
    }

    private void setupTooltipViewForStep(FocoraStep step, int stepIndex) {
        View desiredView = builtInTooltipView;
        if (step.getTooltipViewFactory() != null) {
            View created = step.getTooltipViewFactory().create(getContext(), step, stepIndex, totalSteps, controller);
            if (created != null) {
                desiredView = created;
            }
        } else if (step.getCustomTooltipView() != null) {
            desiredView = step.getCustomTooltipView();
        }

        if (activeTooltipView != desiredView) {
            removeView(activeTooltipView);
            if (desiredView.getParent() instanceof ViewGroup) {
                ((ViewGroup) desiredView.getParent()).removeView(desiredView);
            }
            activeTooltipView = desiredView;
            addView(activeTooltipView, new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
    }

    private void handleNextPressed() {
        if (isAnimating) return;
        onNext.run();
    }

    private RectF calculateTargetRect(FocoraStep step) {
        int[] overlayLocation = new int[2];
        this.getLocationInWindow(overlayLocation);
        float pad = FocoraUtils.dpToPx(getContext(), theme.getSpotlightPaddingDp());

        RectF rect;
        if (step.getTarget() != null) {
            int[] targetLocation = new int[2];
            step.getTarget().getLocationInWindow(targetLocation);

            float relativeX = targetLocation[0] - overlayLocation[0];
            float relativeY = targetLocation[1] - overlayLocation[1];

            rect = new RectF(
                    relativeX - pad,
                    relativeY - pad,
                    relativeX + step.getTarget().getWidth() + pad,
                    relativeY + step.getTarget().getHeight() + pad
            );
        } else if (step.getTargetRect() != null) {
            RectF v = step.getTargetRect();
            float offsetX = step.isTargetInOverlaySpace() ? 0f : overlayLocation[0];
            float offsetY = step.isTargetInOverlaySpace() ? 0f : overlayLocation[1];
            rect = new RectF(
                    v.left - offsetX - pad,
                    v.top - offsetY - pad,
                    v.right - offsetX + pad,
                    v.bottom - offsetY + pad
            );
        } else {
            rect = new RectF();
        }

        if (step.getShape() == FocoraShape.CIRCLE) {
            float cx = rect.centerX(), cy = rect.centerY();
            float r = Math.max(rect.width(), rect.height()) / 2f;
            rect.set(cx - r, cy - r, cx + r, cy + r);
        }
        return rect;
    }

    private float calculateTargetRadius(FocoraStep step, RectF rect) {
        switch (step.getShape()) {
            case CIRCLE: return Math.max(rect.width(), rect.height()) / 2f;
            case PILL: return rect.height() / 2f;
            case RECT: return 0f;
            case ROUNDED_RECT:
            default: return FocoraUtils.dpToPx(getContext(), step.getCustomCornerRadiusDp() > 0 ? step.getCustomCornerRadiusDp() : 12f);
        }
    }

    private int getTargetBgAlpha() {
        return android.graphics.Color.alpha(theme.getOverlayColor());
    }

    private int[] getSafeInsets() {
        int left = 0, top = 0, right = 0, bottom = 0;
        WindowInsets insets = getRootWindowInsets();
        if (insets != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Insets combined = insets.getInsets(
                        WindowInsets.Type.systemBars()
                                | WindowInsets.Type.displayCutout()
                                | WindowInsets.Type.ime()
                );
                left = combined.left;
                top = combined.top;
                right = combined.right;
                bottom = combined.bottom;
            } else {
                left = insets.getSystemWindowInsetLeft();
                top = insets.getSystemWindowInsetTop();
                right = insets.getSystemWindowInsetRight();
                bottom = insets.getSystemWindowInsetBottom();
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    DisplayCutout cutout = insets.getDisplayCutout();
                    if (cutout != null) {
                        left = Math.max(left, cutout.getSafeInsetLeft());
                        top = Math.max(top, cutout.getSafeInsetTop());
                        right = Math.max(right, cutout.getSafeInsetRight());
                        bottom = Math.max(bottom, cutout.getSafeInsetBottom());
                    }
                }
            }
        }

        int[] overlayLocation = new int[2];
        getLocationInWindow(overlayLocation);
        View rootView = getRootView();
        int rootW = rootView != null && rootView.getWidth() > 0 ? rootView.getWidth() : getWidth();
        int rootH = rootView != null && rootView.getHeight() > 0 ? rootView.getHeight() : getHeight();

        int safeLeft = Math.max(0, left - overlayLocation[0]);
        int safeTop = Math.max(0, top - overlayLocation[1]);
        int safeRight = Math.max(0, right - (rootW - overlayLocation[0] - getWidth()));
        int safeBottom = Math.max(0, bottom - (rootH - overlayLocation[1] - getHeight()));
        return new int[]{safeLeft, safeTop, safeRight, safeBottom};
    }

    private void positionTooltip(RectF spotlight, float radius, boolean isEntrance) {
        int[] safeInsets = getSafeInsets();
        float margin = FocoraUtils.dpToPx(getContext(), 24);
        float arrowH = theme.isShowArrow() ? FocoraUtils.dpToPx(getContext(), theme.getArrowSizeDp()) : 0;
        float screenW = getWidth();
        float screenH = getHeight();

        float safeLeft = safeInsets[0] + margin;
        float safeTop = safeInsets[1] + margin;
        float safeRight = Math.max(safeLeft, screenW - safeInsets[2] - margin);
        float safeBottom = Math.max(safeTop, screenH - safeInsets[3] - margin);

        int maxAvailW = Math.max(0, (int) (safeRight - safeLeft));
        int maxAvailH = Math.max(0, (int) (safeBottom - safeTop));
        activeTooltipView.measure(
                MeasureSpec.makeMeasureSpec(maxAvailW, MeasureSpec.AT_MOST),
                MeasureSpec.makeMeasureSpec(maxAvailH, MeasureSpec.AT_MOST)
        );
        float tipH = activeTooltipView.getMeasuredHeight();
        float tipW = activeTooltipView.getMeasuredWidth();

        TooltipPosition preferred = (currentStep != null && currentStep.getTooltipPosition() != null)
                ? currentStep.getTooltipPosition()
                : TooltipPosition.AUTO;

        boolean fitsBelow = spotlight.bottom + tipH + arrowH + margin <= safeBottom;
        boolean fitsAbove = spotlight.top - tipH - arrowH - margin >= safeTop;
        boolean fitsRight = spotlight.right + tipW + arrowH + margin <= safeRight;
        boolean fitsLeft = spotlight.left - tipW - arrowH - margin >= safeLeft;

        TooltipPosition resolved;
        if (preferred == TooltipPosition.ABOVE && fitsAbove) {
            resolved = TooltipPosition.ABOVE;
        } else if (preferred == TooltipPosition.BELOW && fitsBelow) {
            resolved = TooltipPosition.BELOW;
        } else if (preferred == TooltipPosition.LEFT && fitsLeft) {
            resolved = TooltipPosition.LEFT;
        } else if (preferred == TooltipPosition.RIGHT && fitsRight) {
            resolved = TooltipPosition.RIGHT;
        } else if (fitsBelow) {
            resolved = TooltipPosition.BELOW;
        } else if (fitsAbove) {
            resolved = TooltipPosition.ABOVE;
        } else if (fitsRight) {
            resolved = TooltipPosition.RIGHT;
        } else if (fitsLeft) {
            resolved = TooltipPosition.LEFT;
        } else {
            resolved = TooltipPosition.AUTO;
        }

        float targetX;
        float targetY;
        ArrowDrawable.Direction arrowDir;

        switch (resolved) {
            case BELOW:
                targetX = spotlight.centerX() - tipW / 2f;
                targetY = spotlight.bottom + arrowH + margin;
                arrowDir = ArrowDrawable.Direction.UP;
                break;
            case ABOVE:
                targetX = spotlight.centerX() - tipW / 2f;
                targetY = spotlight.top - tipH - arrowH - margin;
                arrowDir = ArrowDrawable.Direction.DOWN;
                break;
            case LEFT:
                targetX = spotlight.left - tipW - arrowH - margin;
                targetY = spotlight.centerY() - tipH / 2f;
                arrowDir = ArrowDrawable.Direction.RIGHT;
                break;
            case RIGHT:
                targetX = spotlight.right + arrowH + margin;
                targetY = spotlight.centerY() - tipH / 2f;
                arrowDir = ArrowDrawable.Direction.LEFT;
                break;
            case AUTO:
            default:
                targetX = spotlight.centerX() - tipW / 2f;
                targetY = safeTop;
                arrowDir = ArrowDrawable.Direction.DOWN;
                break;
        }

        targetX = Math.max(safeLeft, Math.min(targetX, Math.max(safeLeft, safeRight - tipW)));
        targetY = Math.max(safeTop, Math.min(targetY, Math.max(safeTop, safeBottom - tipH)));

        if (activeTooltipView == builtInTooltipView && builtInTooltipView.getArrowView() != null && builtInTooltipView.getArrowView().getDrawable() instanceof ArrowDrawable) {
            ((ArrowDrawable) builtInTooltipView.getArrowView().getDrawable()).setDirection(arrowDir);
        }

        boolean isRtl = getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        if (isRtl && activeTooltipView == builtInTooltipView && builtInTooltipView.getArrowView() != null) {
            builtInTooltipView.getArrowView().setScaleX(-1f);
        }

        if (isEntrance) {
            activeTooltipView.setTranslationX(targetX);
            activeTooltipView.setTranslationY(targetY);
            activeTooltipView.setAlpha(0f);
            activeTooltipView.setScaleX(0.7f);
            activeTooltipView.setScaleY(0.7f);
            activeTooltipView.animate().alpha(1f).scaleX(1f).scaleY(1f)
                    .setDuration(resolveMs(450)).setInterpolator(new OvershootInterpolator(1.2f)).start();
        } else {
            activeTooltipView.animate().translationX(targetX).translationY(targetY)
                    .setDuration(resolveMs(400)).setInterpolator(new DecelerateInterpolator(1.5f)).start();
        }
    }

    private void repositionCurrentStep() {
        if (currentStep == null || getWidth() <= 0 || getHeight() <= 0 || isAnimating) return;
        RectF targetRect = calculateTargetRect(currentStep);
        float targetRadius = calculateTargetRadius(currentStep, targetRect);
        currentSpotlightRect.set(targetRect);
        currentCornerRadius = targetRadius;
        currentShape = currentStep.getShape();
        invalidate();
        positionTooltip(targetRect, targetRadius, false);
    }

    private void runSpotlightAnimation(RectF targetRect, float targetRadius, int targetAlpha, AnimationStyle style, Runnable onComplete) {
        if (currentAnimator != null) currentAnimator.cancel();
        long duration = resolveMs(450);

        if (style == AnimationStyle.NONE || duration == 0L) {
            currentSpotlightRect.set(targetRect);
            currentCornerRadius = targetRadius;
            currentBgAlpha = targetAlpha;
            invalidate();
            if (onComplete != null) onComplete.run();
            return;
        }

        RectF startRect = new RectF(currentSpotlightRect);
        float startRadius = currentCornerRadius;
        int startAlpha = currentBgAlpha;

        currentAnimator = ValueAnimator.ofFloat(0f, 1f);
        currentAnimator.setDuration(duration);
        currentAnimator.setInterpolator(style == AnimationStyle.PULSE ? new OvershootInterpolator(1.5f) : new DecelerateInterpolator(1.5f));

        currentAnimator.addUpdateListener(anim -> {
            float f = anim.getAnimatedFraction();
            if (style != AnimationStyle.FADE) {
                currentSpotlightRect.left   = lerp(startRect.left, targetRect.left, f);
                currentSpotlightRect.top    = lerp(startRect.top, targetRect.top, f);
                currentSpotlightRect.right  = lerp(startRect.right, targetRect.right, f);
                currentSpotlightRect.bottom = lerp(startRect.bottom, targetRect.bottom, f);
                currentCornerRadius = lerp(startRadius, targetRadius, f);
            } else {
                currentSpotlightRect.set(targetRect);
                currentCornerRadius = targetRadius;
            }
            currentBgAlpha = (int) lerp(startAlpha, targetAlpha, f);
            invalidate();
        });

        currentAnimator.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) {
                if (style == AnimationStyle.PULSE) {
                    ValueAnimator pulse = ValueAnimator.ofFloat(1f, 1.08f, 1f);
                    pulse.setDuration(resolveMs(250)).setInterpolator(new OvershootInterpolator(1.2f));
                    pulse.addUpdateListener(a -> {
                        float scale = (float) a.getAnimatedValue();
                        currentSpotlightRect.set(targetRect.left * scale, targetRect.top * scale, targetRect.right * scale, targetRect.bottom * scale);
                        invalidate();
                    });
                    pulse.addListener(new AnimatorListenerAdapter() {
                        @Override public void onAnimationEnd(Animator a) { if (onComplete != null) onComplete.run(); }
                    });
                    pulse.start();
                } else {
                    if (onComplete != null) onComplete.run();
                }
            }
        });
        currentAnimator.start();
    }

    private float lerp(float a, float b, float t) { return a + (b - a) * t; }
    private long resolveMs(long def) { return FocoraUtils.resolveAnimDuration(getContext(), theme.isRespectReducedMotion(), def); }

    @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if ((w != oldw || h != oldh) && w > 0 && h > 0 && currentStep != null && !isAnimating) {
            post(this::repositionCurrentStep);
        }
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float maxRadiusPx = FocoraUtils.dpToPx(getContext(), theme.getPulseRingMaxRadiusDp());
        renderer.render(canvas, getWidth(), getHeight(), currentSpotlightRect, currentCornerRadius, currentBgAlpha, currentShape, theme, pulseFraction, maxRadiusPx);
    }

    @Override protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        renderer.recycleBitmap();
        if (currentAnimator != null) {
            currentAnimator.cancel();
            currentAnimator = null;
        }
        if (pulseAnimator != null) {
            pulseAnimator.cancel();
            pulseAnimator = null;
        }
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            if (currentSpotlightRect.contains(event.getX(), event.getY())) {
                if (currentStep != null) {
                    if (currentStep.getOnTargetClickedAction() != null) {
                        currentStep.getOnTargetClickedAction().run();
                    }
                    if (currentStep.isAdvanceOnTargetTap() || advanceOnTargetTap) {
                        post(this::requestNextStep);
                    }
                }
                blockingCurrentTouchGesture = !allowTargetTouch;
                return !allowTargetTouch;
            }
            blockingCurrentTouchGesture = false;
            if (dismissOnTapOutside) { onSkip.run(); return true; }
            return true;
        }
        if (blockingCurrentTouchGesture) {
            if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                blockingCurrentTouchGesture = false;
            }
            return true;
        }
        return super.onTouchEvent(event);
    }

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        if (dismissOnBackPress && event.getKeyCode() == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
            onSkip.run();
            return true;
        }
        if (dismissOnEscapeKey && event.getKeyCode() == KeyEvent.KEYCODE_ESCAPE) {
            if (event.getAction() == KeyEvent.ACTION_UP) {
                onSkip.run();
            }
            return true;
        }
        return super.dispatchKeyEvent(event);
    }
}