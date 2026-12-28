package com.series.inputdemo;

import android.app.Activity;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final String TAG = "InputDemo";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 48, 48, 48);

        TextView label = new TextView(this);
        label.setText("Input demo: click a button, press a key");
        label.setTextSize(28);

        Button click = new Button(this);
        click.setText("Click me");
        click.setTextSize(28);
        click.setOnClickListener(v -> {
            Log.d(TAG, "onClick thread=" + Thread.currentThread().getName());
            Log.d(TAG, Log.getStackTraceString(new Throwable("onClick call stack")));
        });

        // Blocks the main thread for 8 s so we can watch an ANR build up.
        Button freeze = new Button(this);
        freeze.setText("Freeze main thread 8 s");
        freeze.setTextSize(28);
        freeze.setOnClickListener(v -> {
            Log.d(TAG, "freeze START");
            SystemClock.sleep(8000);
            Log.d(TAG, "freeze END");
        });

        root.addView(label);
        root.addView(click);
        root.addView(freeze);
        setContentView(root);
        Log.d(TAG, "onCreate pid=" + android.os.Process.myPid());
    }

    @Override
    public void onUserInteraction() {
        Log.d(TAG, "onUserInteraction");
        super.onUserInteraction();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        logMotion("dispatchTouchEvent", ev);
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            Log.d(TAG, Log.getStackTraceString(new Throwable("dispatchTouchEvent DOWN call stack")));
        }
        return super.dispatchTouchEvent(ev);
    }

    @Override
    public boolean dispatchGenericMotionEvent(MotionEvent ev) {
        if (ev.getActionMasked() != MotionEvent.ACTION_HOVER_MOVE) {
            logMotion("dispatchGenericMotionEvent", ev);
        }
        return super.dispatchGenericMotionEvent(ev);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent ev) {
        long now = SystemClock.uptimeMillis();
        boolean down = ev.getAction() == KeyEvent.ACTION_DOWN;
        Log.d(TAG, "dispatchKeyEvent " + (down ? "DOWN" : "UP")
                + " " + KeyEvent.keyCodeToString(ev.getKeyCode())
                + " scanCode=" + ev.getScanCode()
                + " deviceId=" + ev.getDeviceId()
                + " source=0x" + Integer.toHexString(ev.getSource())
                + " eventTime=" + ev.getEventTime()
                + " now=" + now
                + " delta=" + (now - ev.getEventTime()) + "ms"
                + " thread=" + Thread.currentThread().getName());
        if (down && ev.getRepeatCount() == 0) {
            Log.d(TAG, Log.getStackTraceString(new Throwable("dispatchKeyEvent DOWN call stack")));
        }
        return super.dispatchKeyEvent(ev);
    }

    private void logMotion(String where, MotionEvent ev) {
        long now = SystemClock.uptimeMillis();
        Log.d(TAG, where + " " + MotionEvent.actionToString(ev.getAction())
                + " deviceId=" + ev.getDeviceId()
                + " source=0x" + Integer.toHexString(ev.getSource())
                + " x=" + ev.getX() + " y=" + ev.getY()
                + " eventTime=" + ev.getEventTime()
                + " now=" + now
                + " delta=" + (now - ev.getEventTime()) + "ms"
                + " thread=" + Thread.currentThread().getName());
    }
}
