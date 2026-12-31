package com.zaki.assistant;

import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.hardware.camera2.CameraManager;
import android.media.AudioManager;
import android.os.*;
import android.speech.*;
import android.provider.Settings;
import android.net.Uri;
import android.widget.Toast;
import java.util.*;

public class WakeService extends Service implements RecognitionListener {
    private SpeechRecognizer recognizer;
    private Intent listenIntent;
    private Handler handler;
    private TextToSpeechEngine voice;
    private boolean active = false;
    private boolean torchOn = false;
    private CameraManager camera;
    private String cameraId;

    @Override public void onCreate() {
        super.onCreate();
        handler = new Handler(Looper.getMainLooper());
        voice = new TextToSpeechEngine(this);
        camera = (CameraManager)getSystemService(CAMERA_SERVICE);
        try {
            for (String id : camera.getCameraIdList()) {
                if (camera.getCameraCharacteristics(id).get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) != null
                    && Boolean.TRUE.equals(camera.getCameraCharacteristics(id).get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE))) {
                    cameraId = id; break;
                }
            }
        } catch (Exception ignored) {}
        createChannel();
    }

    @Override public int onStartCommand(Intent i, int flags, int id) {
        startForeground(41, notification("زکی فعال است و منتظر فرمان شماست"));
        active = true;
        beginListening();
        return START_STICKY;
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel c = new NotificationChannel("zaki_voice", "ZAKI voice assistant",
                NotificationManager.IMPORTANCE_LOW);
            ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(c);
        }
    }

    private Notification notification(String text) {
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(this, "zaki_voice") : new Notification.Builder(this);
        return b.setContentTitle("ZAKI Pro").setContentText(text)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now).setOngoing(true).build();
    }

    private void beginListening() {
        if (!active) return;
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            voice.say("سرویس تشخیص گفتار در این گوشی موجود نیست.");
            return;
        }
        if (recognizer != null) recognizer.destroy();
        recognizer = SpeechRecognizer.createSpeechRecognizer(this);
        recognizer.setRecognitionListener(this);
        listenIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        listenIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        listenIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-AF");
        listenIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "fa-AF");
        listenIntent.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true);
        listenIntent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3);
        try { recognizer.startListening(listenIntent); }
        catch (Exception e) { scheduleRestart(); }
    }

    private void scheduleRestart() {
        if (active) handler.postDelayed(this::beginListening, 900);
    }

    @Override public void onResults(Bundle b) {
        ArrayList<String> results = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        if (results != null && !results.isEmpty()) handle(results.get(0));
        scheduleRestart();
    }
    @Override public void onError(int e) { scheduleRestart(); }
    @Override public void onReadyForSpeech(Bundle p) {}
    @Override public void onBeginningOfSpeech() {}
    @Override public void onRmsChanged(float r) {}
    @Override public void onBufferReceived(byte[] b) {}
    @Override public void onEndOfSpeech() {}
    @Override public void onPartialResults(Bundle b) {}
    @Override public void onEvent(int t, Bundle p) {}

    private void handle(String raw) {
        String s = raw.toLowerCase(Locale.ROOT).replace("‌", " ").trim();
        boolean wake = s.contains("زکی") || s.contains("ذاکی") || s.contains("zaki");
        if (!wake) return;
        String cmd = s.replace("زکی", "").replace("ذاکی", "").replace("zaki", "").trim();
        if (cmd.isEmpty()) { voice.say("بله، گوش می‌دهم."); return; }

        if (cmd.contains("سلام")) voice.say("سلام! چه کمکی می‌توانم بکنم؟");
        else if (cmd.contains("چراغ") || cmd.contains("فلش")) toggleTorch();
        else if (cmd.contains("دوربین")) launch(new Intent("android.media.action.IMAGE_CAPTURE"));
        else if (cmd.contains("گالری") || cmd.contains("عکس")) {
            Intent x = new Intent(Intent.ACTION_VIEW);
            x.setType("image/*"); x.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            safeStart(x, "گالری باز نشد.");
        } else if (cmd.contains("صدا") || cmd.contains("ولوم")) {
            AudioManager a = (AudioManager)getSystemService(AUDIO_SERVICE);
            a.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI);
            voice.say("صدای رسانه افزایش یافت.");
        } else if (cmd.contains("روشنایی")) {
            if (Build.VERSION.SDK_INT >= 23 && !Settings.System.canWrite(this)) {
                Intent x = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:" + getPackageName()));
                x.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); safeStart(x, "تنظیم روشنایی باز نشد.");
                voice.say("لطفاً اجازه تنظیم روشنایی را بدهید.");
            } else {
                try {
                    int v = Settings.System.getInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS);
                    Settings.System.putInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, Math.min(255, v + 35));
                    voice.say("روشنایی افزایش یافت.");
                } catch (Exception e) { voice.say("تنظیم روشنایی انجام نشد."); }
            }
        } else if (cmd.contains("تماس با")) {
            String number = cmd.replace("تماس با", "").replaceAll("[^0-9+]", "");
            if (number.isEmpty()) voice.say("شماره را بعد از عبارت تماس با بگو.");
            else {
                Intent x = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + number));
                x.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); safeStart(x, "صفحه تماس باز نشد.");
                voice.say("شماره در صفحه تماس آماده شد.");
            }
        } else if (cmd.contains("مرورگر") || cmd.contains("کروم")) {
            Intent x = getPackageManager().getLaunchIntentForPackage("com.android.chrome");
            if (x == null) x = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"));
            launch(x);
        } else if (cmd.contains("توقف")) {
            voice.say("گوش‌دادن را متوقف می‌کنم.");
            stopSelf();
        } else voice.say("این فرمان هنوز شناخته نشده است.");
    }

    private void toggleTorch() {
        if (cameraId == null) { voice.say("چراغ‌قوه در دسترس نیست."); return; }
        try {
            torchOn = !torchOn;
            camera.setTorchMode(cameraId, torchOn);
            voice.say(torchOn ? "چراغ‌قوه روشن شد." : "چراغ‌قوه خاموش شد.");
        } catch (Exception e) { voice.say("نتوانستم چراغ‌قوه را کنترل کنم."); }
    }

    private void launch(Intent i) {
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        safeStart(i, "برنامه موردنظر باز نشد.");
    }
    private void safeStart(Intent i, String error) {
        try { startActivity(i); } catch (Exception e) { voice.say(error); }
    }

    @Override public void onDestroy() {
        active = false;
        if (handler != null) handler.removeCallbacksAndMessages(null);
        if (recognizer != null) { recognizer.cancel(); recognizer.destroy(); }
        if (voice != null) voice.close();
        try { if (torchOn && cameraId != null) camera.setTorchMode(cameraId, false); } catch (Exception ignored) {}
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent i) { return null; }

    private static class TextToSpeechEngine {
        private android.speech.tts.TextToSpeech tts;
        TextToSpeechEngine(Context c) {
            tts = new android.speech.tts.TextToSpeech(c, status -> {
                if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                    int r = tts.setLanguage(new Locale("fa"));
                    if (r == android.speech.tts.TextToSpeech.LANG_MISSING_DATA ||
                        r == android.speech.tts.TextToSpeech.LANG_NOT_SUPPORTED) tts.setLanguage(new Locale("en"));
                }
            });
        }
        void say(String s) {
            if (tts != null) tts.speak(s, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "zaki");
        }
        void close() { if (tts != null) { tts.stop(); tts.shutdown(); } }
    }
}
