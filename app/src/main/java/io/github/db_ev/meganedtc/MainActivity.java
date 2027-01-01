package io.github.db_ev.meganedtc;

import static io.github.db_ev.meganedtc.core.Lang.t;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.SearchManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanResult;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import io.github.db_ev.meganedtc.core.Diag;
import io.github.db_ev.meganedtc.core.Dtc;
import io.github.db_ev.meganedtc.core.Ecu;
import io.github.db_ev.meganedtc.core.Elm;
import io.github.db_ev.meganedtc.core.IsoTp;
import io.github.db_ev.meganedtc.core.Lang;
import io.github.db_ev.meganedtc.core.Report;
import io.github.db_ev.meganedtc.core.SimTransport;
import io.github.db_ev.meganedtc.core.Transport;
import io.github.db_ev.meganedtc.io.BleTransport;
import io.github.db_ev.meganedtc.io.StreamTransport;

public final class MainActivity extends Activity {
    private static final int MAX_ROWS = 100, MAX_REPORTS = 50;

    private final Handler ui = new Handler(Looper.getMainLooper());
    private final ExecutorService worker = Executors.newSingleThreadExecutor();

    private volatile Elm elm, opening;
    /** Last connection, even a failed one: log and report can still be shared after disconnecting. */
    private Elm last;
    private volatile boolean cancel;
    private boolean busy, demo;
    /** The result on screen has been saved with the button; prevents duplicates. */
    private boolean saved;
    private String status = "", detail = "";
    private int progress = -1;
    private List<Diag.Result> results = new ArrayList<Diag.Result>();
    private String when = "";
    /** Number of modules the last run was supposed to query. */
    private int planned;
    private int pendingChoice = -1;
    private ScrollView scroll;
    private TextView detailView;
    private ProgressBar bar;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        // Without an explicit choice the phone language decides: German or French, otherwise English.
        Lang.set(getPreferences(MODE_PRIVATE).getString("lang", Locale.getDefault().getLanguage()));
        status = t("Not connected");
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        setContentView(scroll);
        try { Report.version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName; }
        catch (PackageManager.NameNotFoundException e) { Report.version = "?"; }
        render();
        if (!getPreferences(MODE_PRIVATE).getBoolean("notice", false)) notice();
    }

    @Override public void onConfigurationChanged(Configuration c) {
        super.onConfigurationChanged(c);
        boolean night = (c.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        setTheme(R.style.AppTheme);
        getWindow().getDecorView().setBackgroundColor(color(R.color.bg));
        getWindow().setStatusBarColor(color(R.color.bg));
        getWindow().getDecorView().setSystemUiVisibility(night ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        render();
    }

    @Override protected void onDestroy() {
        cancel = true;
        final Elm e = elm, o = opening;
        elm = null;
        // Also stop a connection attempt in progress, or the adapter would stay occupied.
        new Thread() { @Override public void run() {
            if (e != null) e.close();
            if (o != null) o.close();
        } }.start();
        worker.shutdownNow();
        super.onDestroy();
    }

    private void switchLanguage() {
        Lang.next();
        getPreferences(MODE_PRIVATE).edit().putString("lang", Lang.code()).apply();
        status = elm == null ? t("Not connected") : t("Connected");
        detail = elm == null ? "" : connected(elm);
        render();
    }

    /** Shown once on first start; afterwards via the version line. */
    private void notice() {
        new AlertDialog.Builder(this).setTitle(t("Before you start")).setCancelable(false)
            .setMessage(t("This is a private, unofficial app with no connection to Renault. You use it at your own risk.\n\n")
                    + t("• It is only meant for the fully electric Megane E-Tech.\n")
                    + t("• At the regular OBD port, the security gateway often lets little through.\n")
                    + t("• Clearing does not fix the cause. With brake, steering, airbag or high-voltage faults, take the car to a workshop.\n")
                    + t("• Unplug the adapter after use. It drains the 12 V battery, and others could connect to it."))
            .setPositiveButton(t("Got it"), new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int w) {
                    getPreferences(MODE_PRIVATE).edit().putBoolean("notice", true).apply();
                }
            }).show();
    }

    // ---------------------------------------------------------------- User interface

    private int color(int id) { return getColor(id); }
    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private TextView text(String s, float sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(sp); t.setTextColor(color(color));
        if (bold) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return t;
    }

    private void add(ViewGroup p, View v, int topDp) {
        LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(-1, -2);
        l.topMargin = dp(topDp);
        p.addView(v, l);
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable g = new GradientDrawable();
        g.setColor(color(R.color.card)); g.setCornerRadius(dp(12)); g.setStroke(dp(1), color(R.color.line));
        c.setBackground(g);
        return c;
    }

    private Button button(String s, boolean filled, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(s); b.setAllCaps(false); b.setTextSize(16); b.setMinHeight(dp(48));
        b.setStateListAnimator(null);
        int[][] st = {{-android.R.attr.state_enabled}, {}};
        b.setBackgroundTintList(new ColorStateList(st, new int[] {color(R.color.line),
                color(filled ? R.color.accent : R.color.card)}));
        b.setTextColor(new ColorStateList(st, new int[] {color(R.color.muted),
                color(filled ? R.color.onAccent : R.color.accent)}));
        b.setOnClickListener(l);
        return b;
    }

    private void render() {
        int y = scroll.getScrollY();
        scroll.removeAllViews();
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(20), dp(16), dp(32));
        scroll.addView(root);

        add(root, text("MeganE DTC", 26, R.color.ink, true), 0);

        LinearLayout c = card();
        add(c, text(status, 18, R.color.ink, true), 0);
        detailView = text(detail, 14, R.color.muted, false);
        if (detail.length() > 0 || busy) add(c, detailView, 2);
        if (busy) {
            ProgressBar p = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            p.setIndeterminate(progress < 0);
            p.setMax(1000); p.setProgress(Math.max(progress, 0));
            add(c, p, 10);
            bar = p;
            if (progress >= 0) add(c, button(t("Cancel"), false, new View.OnClickListener() {
                @Override public void onClick(View v) { cancel = true; }
            }), 6);
        } else if (elm == null) {
            add(c, button(t("Connect adapter"), true, new View.OnClickListener() {
                @Override public void onClick(View v) { chooseConnection(); }
            }), 12);
        } else {
            add(c, button(t("Read all modules"), true, new View.OnClickListener() {
                @Override public void onClick(View v) { confirmFullScan(); }
            }), 12);
            add(c, button(t("Drivetrain and battery only"), false, new View.OnClickListener() {
                @Override public void onClick(View v) { scan(false); }
            }), 4);
            add(c, button(t("Disconnect"), false, new View.OnClickListener() {
                @Override public void onClick(View v) { disconnect(t("Not connected"), ""); }
            }), 4);
        }
        add(root, c, 14);
        if (!busy) add(root, button(t("Choose equipment"), false, new View.OnClickListener() {
            @Override public void onClick(View v) { chooseEquipment(); }
        }), 8);
        if (!busy && reports().length > 0) add(root, button(t("Saved reports"), false, new View.OnClickListener() {
            @Override public void onClick(View v) { chooseReport(); }
        }), 8);

        if (demo) add(root, text(t("Demo: all values are made up."), 14, R.color.warn, true), 12);
        if (!results.isEmpty()) renderResults(root);
        if (!busy && last != null) add(root, button(t("Share log"), false, new View.OnClickListener() {
            @Override public void onClick(View v) {
                share(t("OBD log"), "MeganE DTC " + Report.version + "\n" + last.log());
            }
        }), 8);
        TextView version = text("Version " + Report.version + t(" · Notes"), 14, R.color.muted, false);
        version.setGravity(Gravity.CENTER);
        version.setMinHeight(dp(48));
        version.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { notice(); }
        });
        add(root, version, 16);
        if (!busy) add(root, button(Lang.other(), false, new View.OnClickListener() {
            @Override public void onClick(View v) { switchLanguage(); }
        }), 0);
        scroll.scrollTo(0, y);
    }

    private void renderResults(LinearLayout root) {
        int clean = 0, clearable = 0;
        StringBuilder ok = new StringBuilder(), absent = new StringBuilder();
        for (Diag.Result r : results) {
            if (!r.dtcs.isEmpty() && r.ecu.group == Ecu.Group.BODY) clearable++;
            if (r.state == Diag.State.OK && r.dtcs.isEmpty()) { clean++; ok.append(ok.length() > 0 ? ", " : "").append(r.ecu.name()); }
            if (r.state == Diag.State.ABSENT) absent.append(absent.length() > 0 ? ", " : "").append(r.ecu.name());
        }
        // Green only if every queried module really gave a clean answer.
        add(root, text(Report.headline(results), 22,
                Report.allClean(results) && planned == results.size() ? R.color.ok : R.color.ink, true), 22);
        String gaps = Report.gaps(results, planned);
        if (!gaps.isEmpty()) add(root, text(gaps, 15, R.color.warn, true), 2);
        if (planned < Ecu.all().size()) add(root, text(t("Only drivetrain and battery were read"), 14, R.color.muted, false), 2);
        add(root, text(t("Read on ") + when, 14, R.color.muted, false), 0);

        for (final Diag.Result r : results) {
            if (r.state == Diag.State.ABSENT || (r.state == Diag.State.OK && r.dtcs.isEmpty())) continue;
            LinearLayout c = card();
            add(c, text(r.ecu.name(), 17, R.color.ink, true), 0);
            if (r.state != Diag.State.OK) add(c, text(r.message, 15, R.color.warn, false), 4);
            for (final Dtc d : r.dtcs.subList(0, Math.min(MAX_ROWS, r.dtcs.size()))) add(c, dtcRow(r, d), 10);
            if (r.dtcs.size() > MAX_ROWS)
                add(c, text((r.dtcs.size() - MAX_ROWS) + t(" more are in the report"), 14, R.color.muted, false), 10);
            if (!r.dtcs.isEmpty()) {
                Button b = button(t("Clear faults"), false, new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        List<Ecu> l = new ArrayList<Ecu>(); l.add(r.ecu); confirmClear(l);
                    }
                });
                b.setEnabled(!busy && elm != null);
                add(c, b, 10);
            }
            add(root, c, 12);
        }

        if (clearable > 1) {
            Button b = button(t("Clear all comfort systems"), false, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    List<Ecu> l = new ArrayList<Ecu>();
                    for (Diag.Result r : results)
                        if (!r.dtcs.isEmpty() && r.ecu.group == Ecu.Group.BODY) l.add(r.ecu);
                    confirmClear(l);
                }
            });
            b.setEnabled(!busy && elm != null);
            add(root, b, 14);
        }
        if (clean > 0) {
            add(root, text(t("No faults"), 15, R.color.ok, true), 18);
            add(root, text(ok.toString(), 14, R.color.muted, false), 2);
        }
        if (absent.length() > 0) {
            add(root, text(t("No response"), 15, R.color.ink, true), 14);
            add(root, text(absent.toString(), 14, R.color.muted, false), 2);
        }
        Button share = button(t("Share report"), false, new View.OnClickListener() {
            @Override public void onClick(View v) { share(t("Fault report"), report()); }
        });
        share.setEnabled(!busy);
        add(root, share, 18);
        Button save = button(t("Save report"), false, new View.OnClickListener() {
            @Override public void onClick(View v) { saveResults(); }
        });
        save.setEnabled(!busy && !saved);
        add(root, save, 4);
        Button close = button(t("Close result"), false, new View.OnClickListener() {
            @Override public void onClick(View v) { closeResults(); }
        });
        close.setEnabled(!busy);
        add(root, close, 4);
    }

    private void saveResults() {
        try { save(report()); }
        catch (IOException x) { message(t("Failed"), t("The report could not be saved: ") + why(x)); return; }
        saved = true;
        toast(t("Report saved"));
        render();
    }

    /** Back to the empty start screen. An existing connection stays open, including its log. */
    private void closeResults() {
        results = new ArrayList<Diag.Result>();
        if (elm == null) { demo = false; last = null; }
        render();
        scroll.scrollTo(0, 0);
    }

    /** The back gesture closes the result first, then the app. */
    @Override public void onBackPressed() {
        if (!busy && !results.isEmpty()) closeResults(); else super.onBackPressed();
    }

    private View dtcRow(final Diag.Result r, final Dtc d) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setMinimumHeight(dp(48));
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout top = new LinearLayout(this);
        TextView code = text(d.text(), 17, R.color.ink, false);
        code.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        top.addView(code, new LinearLayout.LayoutParams(0, -2, 1));
        top.addView(text(d.state(), 14, d.active() ? R.color.bad : d.confirmed() ? R.color.warn : R.color.muted, true));
        row.addView(top);
        String s = d.description() != null ? d.description() + " (" + d.failureType() + ")" : d.failureType();
        row.addView(text(s, 14, R.color.muted, false));
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showDtc(r, d); }
        });
        return row;
    }

    private void showDtc(Diag.Result r, final Dtc d) {
        StringBuilder m = new StringBuilder(r.ecu.name()).append("\n\n");
        if (d.description() != null) m.append(d.description()).append('\n');
        m.append(t("Failure type: ")).append(d.failureType()).append(t("\nState: ")).append(d.state());
        if (d.warningLamp()) m.append(t("\nTriggers a warning indicator"));
        m.append(String.format(Locale.ROOT, t("\nRaw value: %06X, status %02X"), d.code, d.status));
        new AlertDialog.Builder(this).setTitle(d.text()).setMessage(m)
            .setPositiveButton(t("Close"), null)
            .setNeutralButton(t("Search the web"), new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface x, int w) {
                    searchWeb("Renault Megane E-Tech " + d.shortText());
                }
            }).show();
    }

    /**
     * Passes on the search text only; the default browser picks the search engine. If it cannot do that,
     * the system's search app takes over, and failing that the text goes to the clipboard.
     */
    private void searchWeb(String query) {
        Intent search = new Intent(Intent.ACTION_WEB_SEARCH).putExtra(SearchManager.QUERY, query);
        ResolveInfo browser = getPackageManager().resolveActivity(
                new Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")).addCategory(Intent.CATEGORY_BROWSABLE),
                PackageManager.MATCH_DEFAULT_ONLY);
        // "android" is the system's app chooser: no default browser has been set.
        if (browser != null && !browser.activityInfo.packageName.equals("android")
                && start(new Intent(search).setPackage(browser.activityInfo.packageName))) return;
        if (start(search)) return;
        ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText(t("Search"), query));
        toast(t("Search text copied. Paste it into your browser."));
    }

    private boolean start(Intent i) {
        try { startActivity(i); return true; }
        catch (ActivityNotFoundException | SecurityException e) { return false; }
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }

    private void message(String title, String s) {
        if (!isFinishing()) new AlertDialog.Builder(this).setTitle(title).setMessage(s)
                .setPositiveButton("OK", null).show();
    }

    private String report() { return Report.text(when, last, results, planned); }

    private void share(String title, String body) {
        if (body.length() > 150000) body = body.substring(body.length() - 150000);   // intents are limited in size
        Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_SUBJECT, "MeganE DTC – " + title).putExtra(Intent.EXTRA_TEXT, body);
        startActivity(Intent.createChooser(i, title));
    }

    // ---------------------------------------------------------------- Connecting

    private void chooseConnection() {
        new AlertDialog.Builder(this).setTitle(t("Connect adapter"))
            .setItems(new String[] {t("Bluetooth: paired device"), t("Bluetooth LE: scan"), t("Wi-Fi adapter"),
                                    t("Demo without a car")},
                new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        if (which <= 1) { if (bluetoothReady(which)) { if (which == 0) choosePaired(); else scanBle(); } }
                        else if (which == 2) askWifi();
                        else connect(new SimTransport(120), true);
                    }
                }).show();
    }

    private BluetoothAdapter bluetooth() {
        BluetoothManager m = (BluetoothManager) getSystemService(Context.BLUETOOTH_SERVICE);
        return m == null ? null : m.getAdapter();
    }

    private boolean bluetoothReady(int choice) {
        List<String> need = new ArrayList<String>();
        if (Build.VERSION.SDK_INT >= 31) {
            need.add("android.permission.BLUETOOTH_CONNECT");
            need.add("android.permission.BLUETOOTH_SCAN");
        } else if (choice == 1) need.add(Manifest.permission.ACCESS_FINE_LOCATION);
        List<String> missing = new ArrayList<String>();
        for (String p : need) if (checkSelfPermission(p) != PackageManager.PERMISSION_GRANTED) missing.add(p);
        if (!missing.isEmpty()) {
            pendingChoice = choice;
            requestPermissions(missing.toArray(new String[0]), 1);
            return false;
        }
        BluetoothAdapter a = bluetooth();
        if (a == null) { message("Bluetooth", t("This device has no Bluetooth.")); return false; }
        if (!a.isEnabled()) {
            pendingChoice = choice;
            startActivityForResult(new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE), 2);
            return false;
        }
        return true;
    }

    private void resume() {
        int c = pendingChoice;
        pendingChoice = -1;
        if (c >= 0 && bluetoothReady(c)) { if (c == 0) choosePaired(); else scanBle(); }
    }

    @Override public void onRequestPermissionsResult(int code, String[] p, int[] grants) {
        if (grants.length == 0) return;
        for (int g : grants) if (g != PackageManager.PERMISSION_GRANTED) {
            pendingChoice = -1;
            message(t("Permission missing"), t("Without this permission the app cannot find the adapter. ")
                    + t("You can allow it in the Android settings under Apps, MeganE DTC."));
            return;
        }
        resume();
    }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        if (code == 2 && result == RESULT_OK) resume(); else pendingChoice = -1;
    }

    private static String label(BluetoothDevice d) {
        String n = d.getName();
        return n != null ? n : d.getAddress();
    }

    private void choosePaired() {
        final List<BluetoothDevice> l = new ArrayList<BluetoothDevice>(bluetooth().getBondedDevices());
        if (l.isEmpty()) {
            message(t("No paired device"), t("Pair the adapter in the Android settings first ")
                    + t("(PIN usually 1234 or 0000), or use the Bluetooth LE scan."));
            return;
        }
        String[] n = new String[l.size()];
        for (int i = 0; i < n.length; i++) n[i] = label(l.get(i));
        new AlertDialog.Builder(this).setTitle(t("Paired devices"))
            .setItems(n, new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface x, int i) {
                    BluetoothDevice d = l.get(i);
                    connect(d.getType() == BluetoothDevice.DEVICE_TYPE_LE
                            ? new BleTransport(getApplicationContext(), d, label(d))
                            : new StreamTransport.Classic(d, label(d)), false);
                }
            }).show();
    }

    private void scanBle() {
        final BluetoothLeScanner scanner = bluetooth().getBluetoothLeScanner();
        if (scanner == null) { message("Bluetooth", t("Bluetooth LE is not ready.")); return; }
        final List<BluetoothDevice> found = new ArrayList<BluetoothDevice>();
        final ArrayAdapter<String> names = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1);
        final ScanCallback cb = new ScanCallback() {
            @Override public void onScanResult(int type, ScanResult r) {
                BluetoothDevice d = r.getDevice();
                String n = r.getScanRecord() != null ? r.getScanRecord().getDeviceName() : null;
                if (n == null) n = d.getName();
                if (n == null || found.contains(d)) return;
                found.add(d); names.add(n + "\n" + d.getAddress());      // names can be forged and are often duplicated
            }
            @Override public void onScanFailed(int e) { toast(t("Scan failed (") + e + ")"); }
        };
        final Runnable stop = new Runnable() {
            @Override public void run() {
                try { scanner.stopScan(cb); } catch (RuntimeException ignored) { }   // Bluetooth has been switched off meanwhile
            }
        };
        scanner.startScan(cb);
        ui.postDelayed(stop, 20000);
        AlertDialog dlg = new AlertDialog.Builder(this).setTitle(t("Looking for adapters …"))
            .setAdapter(names, new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface x, int i) {
                    connect(new BleTransport(getApplicationContext(), found.get(i), names.getItem(i).split("\n")[0]), false);
                }
            }).setNegativeButton(t("Cancel"), null).create();
        dlg.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override public void onDismiss(DialogInterface x) { ui.removeCallbacks(stop); stop.run(); }
        });
        dlg.show();
    }

    private void askWifi() {
        final SharedPreferences prefs = getPreferences(MODE_PRIVATE);
        final EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setText(prefs.getString("wifi", "192.168.0.10:35000"));
        LinearLayout box = new LinearLayout(this);
        box.setPadding(dp(24), dp(8), dp(24), 0);
        box.addView(e, new LinearLayout.LayoutParams(-1, -2));
        new AlertDialog.Builder(this).setTitle(t("Address of the Wi-Fi adapter")).setView(box)
            .setNegativeButton(t("Cancel"), null)
            .setPositiveButton(t("Connect"), new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface x, int w) {
                    String s = e.getText().toString().trim();
                    int i = s.lastIndexOf(':');
                    try {
                        int port = i < 0 ? 35000 : Integer.parseInt(s.substring(i + 1));
                        String host = i < 0 ? s : s.substring(0, i);
                        if (host.isEmpty() || port < 1 || port > 65535) throw new NumberFormatException();
                        prefs.edit().putString("wifi", s).apply();
                        connect(new StreamTransport.Wifi(getApplicationContext(), host, port), false);
                    } catch (NumberFormatException ex) { message(t("Invalid address"), t("Example: 192.168.0.10:35000")); }
                }
            }).show();
    }

    private void begin(String s, int p) {
        busy = true; cancel = false; status = s; detail = ""; progress = p;
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        render();
    }

    private void end(String s, String d) {
        busy = false; progress = -1; status = s; detail = d;
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        render();
    }

    /** Runs something on the UI thread as long as the app is still open. */
    private void post(final Runnable r) {
        ui.post(new Runnable() { @Override public void run() { if (!isDestroyed()) r.run(); } });
    }

    private void connect(final Transport t, final boolean isDemo) {
        if (busy) return;
        results = new ArrayList<Diag.Result>();
        demo = isDemo;
        final Elm e = new Elm(t);
        last = e;
        begin(t("Connecting to ") + t.name() + " …", -1);
        worker.execute(new Runnable() {
            @Override public void run() {
                opening = e;
                try {
                    e.open();
                    if (isDestroyed()) { e.close(); return; }
                    post(new Runnable() { @Override public void run() { elm = e; opening = null; end(t("Connected"), connected(e)); } });
                } catch (final IOException | RuntimeException x) {
                    e.close();
                    post(new Runnable() { @Override public void run() {
                        demo = false; opening = null;
                        end(t("Not connected"), "");
                        message(t("Connection failed"), why(x));
                    } });
                }
            }
        });
    }

    private static String why(Exception e) { return e.getMessage() != null ? e.getMessage() : e.toString(); }

    private String connected(Elm e) { return e.name() + ", " + e.version + t(", 12 V supply ") + e.voltage; }

    private void disconnect(String s, String d) {
        final Elm e = elm;
        elm = null;                          // results stay visible, clearing requires a new connection
        if (results.isEmpty()) demo = false;
        if (e != null) worker.execute(new Runnable() { @Override public void run() { e.close(); } });
        end(s, d);
    }

    // ---------------------------------------------------------------- Reading

    /** Ticked optional equipment; empty if nothing is selected. */
    private EnumSet<Ecu.Option> equipment() {
        EnumSet<Ecu.Option> s = EnumSet.noneOf(Ecu.Option.class);
        for (Ecu.Option o : Ecu.Option.values())
            if (getPreferences(MODE_PRIVATE).getBoolean("option_" + o.name(), false)) s.add(o);
        return s;
    }

    private void chooseEquipment() {
        final Ecu.Option[] o = Ecu.Option.values();
        String[] n = new String[o.length];
        final boolean[] on = new boolean[o.length];
        for (int i = 0; i < o.length; i++) { n[i] = o[i].label(); on[i] = equipment().contains(o[i]); }
        new AlertDialog.Builder(this).setTitle(t("What does your car have?"))
            .setMultiChoiceItems(n, on, new DialogInterface.OnMultiChoiceClickListener() {
                @Override public void onClick(DialogInterface d, int i, boolean checked) { on[i] = checked; }
            })
            .setNegativeButton(t("Cancel"), null)
            .setPositiveButton(t("Save"), new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int w) {
                    SharedPreferences.Editor e = getPreferences(MODE_PRIVATE).edit();
                    for (int i = 0; i < o.length; i++) e.putBoolean("option_" + o[i].name(), on[i]);
                    e.apply();
                }
            }).show();
    }

    private void confirmFullScan() {
        new AlertDialog.Builder(this).setTitle(t("Car ready?"))
            .setMessage(t("The car must be unlocked, stationary, in P and showing READY. It must not be charging."))
            .setNegativeButton(t("Cancel"), null)
            .setPositiveButton(t("Read"), new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int w) { scan(true); }
            }).show();
    }

    private void scan(final boolean all) {
        final Elm e = elm;
        if (e == null || busy) return;
        results = new ArrayList<Diag.Result>();
        final List<Ecu> wanted = Ecu.with(equipment());
        begin(t("Reading faults …"), 0);
        worker.execute(new Runnable() {
            @Override public void run() {
                final List<Ecu> l = new ArrayList<Ecu>();
                for (Ecu x : wanted) if (all || x.group == Ecu.Group.DRIVE) l.add(x);
                final List<Diag.Result> out = new ArrayList<Diag.Result>();
                Diag diag = new Diag(e);
                boolean answered = false;
                try {
                    diag.sessions = all;                 // the user has confirmed there that the car is stationary
                    diag.scan(l, new Diag.Progress() {
                        @Override public boolean cancelled() { return cancel; }
                        @Override public void at(int i, Ecu x) {
                        final String n = x.name();
                        final int p = 1000 * i / l.size();
                        post(new Runnable() { @Override public void run() {
                            detail = n; progress = p;     // do not rebuild, or a tap on "Cancel" could get lost
                            detailView.setText(n); bar.setProgress(p);
                        } });
                        }
                    }, out);
                    for (Diag.Result r : out) answered |= r.state != Diag.State.ABSENT;
                } catch (final IOException | RuntimeException x) {
                    post(new Runnable() { @Override public void run() { show(out, l.size()); } });
                    failed(e, x, "");
                    return;
                }
                final boolean any = answered, stopped = cancel;
                post(new Runnable() { @Override public void run() {
                    show(out, l.size());
                    end(stopped ? t("Cancelled") : t("Connected"), connected(e));
                    if (!any && !stopped) message(t("No module responds"),
                            t("Switch the car to READY and try again. If nothing changes, ")
                            + t("the security gateway is probably blocking access. That is common at the regular OBD port. ")
                            + t("“Share log” shows you the raw data."));
                } });
            }
        });
    }

    private void show(List<Diag.Result> out, int count) {
        when = new SimpleDateFormat(t("yyyy-MM-dd HH:mm"), Locale.ROOT).format(new Date());
        results = out;
        saved = false;
        planned = count;
    }

    /** Bus errors keep the connection open, everything else closes it. */
    private void failed(final Elm e, final Exception x, final String done) {
        final boolean keep = x instanceof Elm.BusError || x instanceof IsoTp.Incomplete;
        if (!keep) e.close();
        post(new Runnable() { @Override public void run() {
            if (keep) end(t("Connected"), connected(e));
            else disconnect(t("Not connected"), "");
            message(t("Failed"), (done.isEmpty() ? "" : done + "\n") + why(x));
        } });
    }

    // ---------------------------------------------------------------- Clearing

    private void confirmClear(final List<Ecu> ecus) {
        boolean safety = false, drive = false;
        StringBuilder m = new StringBuilder();
        for (Ecu e : ecus) { m.append("• ").append(e.name()).append('\n'); safety |= e.group == Ecu.Group.SAFETY; drive |= e.group == Ecu.Group.DRIVE; }
        m.append(t("\nThe report is saved on the phone first. Clearing does not fix the cause: ")
                + t("active faults come back, and the workshop loses clues."));
        if (elm != null && !elm.voltageOk) m.append(t("\n\nThe adapter does not measure the 12 V supply correctly. ")
                + t("The app therefore cannot detect a weak battery: only clear while the car shows READY."));
        if (safety) m.append(t("\n\nCaution: this is a safety system. Only clear it once the cause has been fixed. ")
                + t("With brake, steering or airbag faults, take the car to a workshop."));
        if (drive) m.append(t("\n\nCaution: this belongs to the high-voltage drivetrain. A fault here can block charging or driving ")
                + t("because something really is broken. Do not clear it if a warning light is on or an isolation fault is listed."));
        final CheckBox standing = new CheckBox(this);
        standing.setText(t("The car is stationary, in P and showing READY"));
        standing.setTextSize(16);
        standing.setMinHeight(dp(48));
        LinearLayout box = new LinearLayout(this);
        box.setPadding(dp(20), dp(8), dp(20), 0);
        box.addView(standing, new LinearLayout.LayoutParams(-1, -2));
        final Button go = new AlertDialog.Builder(this).setTitle(t("Clear faults permanently?")).setMessage(m).setView(box)
            .setNegativeButton(t("Cancel"), null)
            .setPositiveButton(t("Clear"), new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int w) { if (standing.isChecked()) clear(ecus); }
            }).show().getButton(DialogInterface.BUTTON_POSITIVE);
        go.setFilterTouchesWhenObscured(true);
        go.setEnabled(false);
        standing.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton v, boolean on) { go.setEnabled(on); }
        });
    }

    /** Call only after the "car is stationary" box has been ticked. */
    private void clear(final List<Ecu> ecus) {
        final Elm e = elm;
        if (e == null || busy) return;
        final String before = report();
        try { save(before); }
        catch (IOException x) { message(t("Not cleared"), t("The report could not be saved: ") + why(x)); return; }
        final List<Diag.Result> seen = new ArrayList<Diag.Result>(results);
        begin(t("Clearing faults …"), -1);
        worker.execute(new Runnable() {
            @Override public void run() {
                Diag diag = new Diag(e);
                final List<Diag.Result> fresh = new ArrayList<Diag.Result>();
                final StringBuilder msg = new StringBuilder();
                String current = "";
                try {
                    for (Ecu x : ecus) {
                        current = x.name();
                        List<Dtc> shown = new ArrayList<Dtc>();
                        for (Diag.Result r : seen) if (r.ecu.tx.equals(x.tx)) shown.addAll(r.dtcs);
                        Diag.ClearResult c = diag.clear(x, shown, true);
                        if (c.after != null && c.after.state == Diag.State.OK) fresh.add(c.after);
                        msg.append(x.name()).append(": ").append(outcome(c)).append('\n');
                        if (c.outcome == Diag.Outcome.STOP) break;
                    }
                } catch (final IOException | RuntimeException x) { 
                    failed(e, x, msg + current + t(": result unclear, please read again\n"));
                    return;
                }
                post(new Runnable() { @Override public void run() {
                    saved = false;                       // the modules have been read again
                    for (Diag.Result f : fresh)
                        for (int i = 0; i < results.size(); i++)
                            if (results.get(i).ecu.tx.equals(f.ecu.tx)) results.set(i, f);
                    end(t("Connected"), connected(e));
                    new AlertDialog.Builder(MainActivity.this).setTitle(t("Result")).setMessage(msg.toString().trim())
                        .setPositiveButton("OK", null)
                        .setNeutralButton(t("Share old report"), new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface d, int w) { share(t("Report before clearing"), before); }
                        }).show();
                } });
            }
        });
    }

    private static String outcome(Diag.ClearResult c) {
        int n = c.after == null ? 0 : c.after.dtcs.size();
        switch (c.outcome) {
            case CLEARED: return t("cleared");
            case EMPTY: return t("had no faults left");
            case RETURNED: return t("cleared, but ") + (n == 1 ? t("1 fault came") : n + t(" faults came")) + t(" back immediately");
            case UNCLEAR: return t("result unclear, please read again");
            default: return t("not cleared. ") + c.message;
        }
    }

    // ---------------------------------------------------------------- Reports

    /** In the app's private storage: other apps cannot access it. */
    private File reportDir() { return new File(getFilesDir(), "reports"); }

    /** Newest first; the name starts with the date. */
    private File[] reports() {
        File[] f = reportDir().listFiles();
        if (f == null) return new File[0];
        Arrays.sort(f, Collections.reverseOrder());
        return f;
    }

    private void save(String s) throws IOException {
        File dir = reportDir();
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException(t("No storage"));
        String n = new SimpleDateFormat("yyyy-MM-dd HH-mm-ss", Locale.ROOT).format(new Date()) + (demo ? " Demo" : "") + ".txt";
        try (FileOutputStream o = new FileOutputStream(new File(dir, n))) {
            o.write(s.getBytes("UTF-8"));
            o.getFD().sync();
        }
        File[] f = reports();
        for (int i = MAX_REPORTS; i < f.length; i++) f[i].delete();
    }

    private void chooseReport() {
        final File[] f = reports();
        String[] n = new String[f.length];
        for (int i = 0; i < n.length; i++) n[i] = title(f[i]);
        new AlertDialog.Builder(this).setTitle(t("Saved reports"))
            .setItems(n, new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int i) { showReport(f[i]); }
            })
            .setPositiveButton(t("Close"), null)
            .setNeutralButton(t("Delete all"), new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int w) { confirmDelete(f); }
            }).show();
    }

    private static String title(File f) { return f.getName().replace(".txt", ""); }

    private void showReport(final File f) {
        byte[] b = new byte[(int) f.length()];
        String s;
        try (DataInputStream in = new DataInputStream(new FileInputStream(f))) {
            in.readFully(b);
            s = new String(b, "UTF-8");
        } catch (IOException e) { s = null; }
        final String body = s;
        AlertDialog.Builder a = new AlertDialog.Builder(this).setTitle(title(f))
            .setMessage(body != null ? body : t("This report cannot be read."))
            .setNegativeButton(t("Close"), null)
            .setNeutralButton(t("Delete report"), new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int w) { confirmDelete(f); }
            });
        if (body != null) a.setPositiveButton(t("Share"), new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface d, int w) { share(t("Fault report"), body); }
        });
        a.show();
    }

    /** Deletes files on the phone only; this has nothing to do with the car. */
    private void confirmDelete(final File... files) {
        new AlertDialog.Builder(this)
            .setTitle(files.length == 1 ? t("Delete report?") : t("Delete all ") + files.length + t(" reports?"))
            .setMessage((files.length == 1 ? t("The report from ") + title(files[0]) + t(" will be") : t("They will be"))
                    + t(" permanently deleted from the phone. Nothing changes in the car."))
            .setNegativeButton(t("Cancel"), null)
            .setPositiveButton(t("Delete"), new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int w) {
                    int left = 0;
                    for (File f : files) if (!f.delete() && f.exists()) left++;
                    saved = false;                       // the report on screen may be among them
                    toast(left > 0 ? left + t(" not deleted") : files.length == 1 ? t("Report deleted") : t("Reports deleted"));
                    render();
                    if (reports().length > 0) chooseReport();
                }
            }).show();
    }
}
