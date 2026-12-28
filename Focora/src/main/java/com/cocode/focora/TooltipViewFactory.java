package com.cocode.focora;

import android.content.Context;
import android.view.View;

public interface TooltipViewFactory {
    View create(Context context, FocoraStep step, int stepIndex, int totalSteps, FocoraController controller);
}
