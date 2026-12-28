package com.cocode.focora;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;

import com.cocode.focora.internal.FocoraOverlayView;
import com.cocode.focora.internal.FocoraPrefs;

import java.util.ArrayList;
import java.util.List;

public final class Focora {

    private final Activity activity;
    private final List<FocoraStep> steps;
    private final FocoraTheme theme;
    private final String tutorialKey;
    private final boolean resetOnStart;
    private final boolean dismissOnBackPress;
    private final boolean dismissOnEscapeKey;
    private final boolean dismissOnTapOutside;
    private final boolean advanceOnTargetTap;
    private final boolean allowTargetTouch;
    private final long startDelayMs;
    private final FocoraListener listener;
    private final AnimationStyle globalAnimationStyle;
    private final boolean showNewStepsOnly;

    private int currentStepIndex = 0;
    private FocoraOverlayView overlayView;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private boolean isRunning = false;

    private Focora(Builder b) {
        this.activity = b.activity;
        this.steps = new ArrayList<>(b.steps);
        this.theme = b.theme != null ? b.theme : FocoraTheme.defaultLight();
        this.tutorialKey = b.tutorialKey;
        this.resetOnStart = b.resetOnStart;
        this.dismissOnBackPress = b.dismissOnBackPress;
        this.dismissOnEscapeKey = b.dismissOnEscapeKey;
        this.dismissOnTapOutside = b.dismissOnTapOutside;
        this.advanceOnTargetTap = b.advanceOnTargetTap;
        this.allowTargetTouch = b.allowTargetTouch;
        this.startDelayMs = b.startDelayMs;
        this.listener = b.listener;
        this.globalAnimationStyle = b.globalAnimationStyle;
        this.showNewStepsOnly = b.showNewStepsOnly;

        attachLifecycle();
    }

    public void start() {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (steps.isEmpty()) return;

        if (tutorialKey != null && resetOnStart) {
            FocoraPrefs.reset(activity, tutorialKey);
        }

        if (tutorialKey != null) {
            boolean hasCompleted = FocoraPrefs.hasCompleted(activity, tutorialKey);
            int seenSteps = FocoraPrefs.getSeenStepCount(activity, tutorialKey);

            if (showNewStepsOnly) {
                if (seenSteps > 0) {
                    if (seenSteps >= steps.size()) return;
                    currentStepIndex = seenSteps;
                } else if (hasCompleted) {
                    return;
                }
            } else {
                if (hasCompleted) return;
            }
        }

        if (startDelayMs > 0) {
            mainHandler.postDelayed(this::beginFirstStep, startDelayMs);
        } else {
            beginFirstStep();
        }
    }

    public void next() {
        if (!isRunning || overlayView == null) return;
        overlayView.requestNextStep();
    }

    public void previous() {
        if (!isRunning || currentStepIndex <= 0) return;
        currentStepIndex--;
        showStep(currentStepIndex);
    }

    public void goToStep(int index) {
        if (!isRunning || index < 0 || index >= steps.size()) return;
        currentStepIndex = index;
        showStep(currentStepIndex);
    }

    public void dismiss() {
        if (isRunning) completeSession();
    }

    public static void reset(Activity context, String tutorialKey) {
        FocoraPrefs.reset(context, tutorialKey);
    }

    public static void reset(Context context, String tutorialKey) {
        FocoraPrefs.reset(context, tutorialKey);
    }

    public static void markCompleted(Context context, String tutorialKey, int stepCount) {
        int currentSaved = FocoraPrefs.getSeenStepCount(context, tutorialKey);
        FocoraPrefs.setSeenStepCount(context, tutorialKey, Math.max(currentSaved, stepCount));
    }

    public static boolean hasCompleted(Context context, String tutorialKey) {
        return FocoraPrefs.hasCompleted(context, tutorialKey);
    }

    public static int getSeenStepCount(Context context, String tutorialKey) {
        return FocoraPrefs.getSeenStepCount(context, tutorialKey);
    }

    public boolean isRunning() { return isRunning; }
    public int getStepCount() { return steps.size(); }
    public int getCurrentStepIndex() { return isRunning ? currentStepIndex : -1; }

    private void beginFirstStep() {
        isRunning = true;
        showStep(currentStepIndex);
    }

    private void showStep(int index) {
        if (index >= steps.size()) {
            completeSession();
            return;
        }

        FocoraStep step = steps.get(index);
        View target = step.getTarget();

        if (target == null) {
            if (step.hasVirtualTarget()) {
                renderStep(step, index);
            } else {
                currentStepIndex++;
                showStep(currentStepIndex);
            }
            return;
        }

        if (target.getVisibility() != View.VISIBLE) {
            currentStepIndex++;
            showStep(currentStepIndex);
            return;
        }

        if (target.getWidth() == 0 || target.getHeight() == 0) {
            target.getViewTreeObserver().addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    target.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    renderStep(step, index);
                }
            });
        } else {
            renderStep(step, index);
        }
    }

    private void renderStep(FocoraStep step, int index) {
        AnimationStyle anim = (step.getAnimationStyle() != AnimationStyle.EXPAND)
                ? step.getAnimationStyle() : globalAnimationStyle;

        boolean effectiveAllowTargetTouch = step.getAllowTargetTouch() != null
                ? step.getAllowTargetTouch()
                : allowTargetTouch;

        if (overlayView == null) {
            FocoraController controller = new FocoraController() {
                @Override public void next() { Focora.this.next(); }
                @Override public void previous() { Focora.this.previous(); }
                @Override public void dismiss() { Focora.this.dismiss(); }
            };
            overlayView = new FocoraOverlayView(
                    activity, theme, steps.size(), dismissOnBackPress, dismissOnEscapeKey,
                    this::onNextTapped, this::onSkipTapped, controller
            );
            ViewGroup root = activity.findViewById(android.R.id.content);
            root.addView(overlayView);
            overlayView.setAdvanceOnTargetTap(step.isAdvanceOnTargetTap() || advanceOnTargetTap);
            overlayView.setDismissOnTapOutside(step.isDismissOnTapOutside() || dismissOnTapOutside);
            overlayView.setAllowTargetTouch(effectiveAllowTargetTouch);
            overlayView.animateEntrance(step, index, anim, () -> {
                if (listener != null) listener.onStepShown(index, step);
                if (step.getOnStepShownAction() != null) step.getOnStepShownAction().run();
            });
        } else {
            overlayView.setAdvanceOnTargetTap(step.isAdvanceOnTargetTap() || advanceOnTargetTap);
            overlayView.setDismissOnTapOutside(step.isDismissOnTapOutside() || dismissOnTapOutside);
            overlayView.setAllowTargetTouch(effectiveAllowTargetTouch);
            overlayView.animateTransition(step, index, anim, () -> {
                if (listener != null) listener.onStepShown(index, step);
                if (step.getOnStepShownAction() != null) step.getOnStepShownAction().run();
            });
        }
    }

    private void onNextTapped() {
        if (listener != null) listener.onStepDismissed(currentStepIndex);
        currentStepIndex++;
        showStep(currentStepIndex);
    }

    private void onSkipTapped() {
        if (listener != null) listener.onSkipped(currentStepIndex);
        completeSession();
    }

    private void completeSession() {
        isRunning = false;
        if (tutorialKey != null) {
            int currentSaved = FocoraPrefs.getSeenStepCount(activity, tutorialKey);
            FocoraPrefs.setSeenStepCount(activity, tutorialKey, Math.max(currentSaved, steps.size()));
        }

        if (overlayView != null) {
            overlayView.animateExit(() -> {
                ViewGroup root = activity.findViewById(android.R.id.content);
                if (root != null && overlayView != null) root.removeView(overlayView);
                overlayView = null;
                mainHandler.removeCallbacksAndMessages(null);
                if (listener != null) listener.onCompleted();
            });
        } else {
            mainHandler.removeCallbacksAndMessages(null);
            if (listener != null) listener.onCompleted();
        }
    }

    private void attachLifecycle() {
        if (activity == null || activity.getApplication() == null) return;
        activity.getApplication().registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity a, Bundle b) {}
            @Override public void onActivityStarted(Activity a) {}
            @Override public void onActivityResumed(Activity a) {}
            @Override public void onActivityPaused(Activity a) {}
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}

            @Override
            public void onActivityDestroyed(Activity a) {
                if (a == activity) {
                    activity.getApplication().unregisterActivityLifecycleCallbacks(this);
                    if (overlayView != null) {
                        ViewGroup root = activity.findViewById(android.R.id.content);
                        if (root != null) root.removeView(overlayView);
                        overlayView = null;
                    }
                    isRunning = false;
                    mainHandler.removeCallbacksAndMessages(null);
                }
            }
        });
    }

    public static final class Builder {
        private final Activity activity;
        private final List<FocoraStep> steps = new ArrayList<>();
        private FocoraTheme theme = null;
        private String tutorialKey = null;
        private boolean resetOnStart = false;
        private boolean dismissOnBackPress = true;
        private boolean dismissOnEscapeKey = true;
        private boolean dismissOnTapOutside = false;
        private boolean advanceOnTargetTap = false;
        private boolean allowTargetTouch = true;
        private long startDelayMs = 0L;
        private FocoraListener listener = null;
        private AnimationStyle globalAnimationStyle = AnimationStyle.EXPAND;
        private boolean showNewStepsOnly = true;

        public Builder(Activity activity) {
            this.activity = activity;
        }

        public Builder addStep(FocoraStep step) { steps.add(step); return this; }
        public Builder addStep(View target, String title, String description) {
            steps.add(new FocoraStep.Builder(target).title(title).description(description).build());
            return this;
        }
        public Builder addStep(RectF targetRect, String title, String description) {
            steps.add(new FocoraStep.Builder(targetRect).title(title).description(description).build());
            return this;
        }
        public Builder addStep(float cx, float cy, float radiusPx, String title, String description) {
            steps.add(new FocoraStep.Builder(cx, cy, radiusPx).title(title).description(description).build());
            return this;
        }
        public Builder addStep(float left, float top, float right, float bottom, String title, String description) {
            steps.add(new FocoraStep.Builder(left, top, right, bottom).title(title).description(description).build());
            return this;
        }
        public Builder theme(FocoraTheme theme) { this.theme = theme; return this; }
        public Builder tutorialKey(String key) { this.tutorialKey = key; return this; }
        public Builder resetOnStart(boolean reset) { this.resetOnStart = reset; return this; }
        public Builder dismissOnBackPress(boolean dismiss) { this.dismissOnBackPress = dismiss; return this; }
        public Builder dismissOnEscapeKey(boolean dismiss) { this.dismissOnEscapeKey = dismiss; return this; }
        public Builder dismissOnTapOutside(boolean dismiss) { this.dismissOnTapOutside = dismiss; return this; }
        public Builder advanceOnTargetTap(boolean advance) { this.advanceOnTargetTap = advance; return this; }
        public Builder allowTargetTouch(boolean allow) { this.allowTargetTouch = allow; return this; }
        public Builder startDelay(long ms) { this.startDelayMs = ms; return this; }
        public Builder listener(FocoraListener listener) { this.listener = listener; return this; }
        public Builder animationStyle(AnimationStyle style) { this.globalAnimationStyle = style; return this; }
        public Builder showNewStepsOnly(boolean showNew) { this.showNewStepsOnly = showNew; return this; }

        public Focora build() {
            if (steps.isEmpty()) throw new IllegalStateException("Focora: No steps added.");
            return new Focora(this);
        }
    }
}