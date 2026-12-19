package app.maya;
import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.view.accessibility.AccessibilityEvent;
public class MayaAccess extends AccessibilityService {
    public static MayaAccess instance;
    @Override protected void onServiceConnected() { super.onServiceConnected(); instance = this; }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {}
    @Override public void onInterrupt() {}
    public void performScroll(String direction) {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.N) return;
        Path path = new Path();
        if ("up".equalsIgnoreCase(direction)) { path.moveTo(500, 600); path.lineTo(500, 1400); }
        else { path.moveTo(500, 1400); path.lineTo(500, 600); }
        GestureDescription.Builder b = new GestureDescription.Builder();
        b.addStroke(new GestureDescription.StrokeDescription(path, 0, 350));
        dispatchGesture(b.build(), null, null);
    }
}
