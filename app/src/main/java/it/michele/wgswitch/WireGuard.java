package it.michele.wgswitch;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

/** Comanda l'app WireGuard ufficiale tramite i suoi intent pubblici. */
final class WireGuard {
    static final String PACKAGE = "com.wireguard.android";
    static final String PERMISSION = "com.wireguard.android.permission.CONTROL_TUNNELS";
    private static final String ACTION_UP = "com.wireguard.android.action.SET_TUNNEL_UP";
    private static final String ACTION_DOWN = "com.wireguard.android.action.SET_TUNNEL_DOWN";

    /** Stessa regola dell'app WireGuard (Tunnel.NAME_PATTERN): un nome diverso non esiste per lei. */
    private static final java.util.regex.Pattern NAME = java.util.regex.Pattern.compile("[a-zA-Z0-9_=+.-]{1,15}");

    private WireGuard() {}

    /** null se il nome può esistere in WireGuard, altrimenti il motivo per cui non può. */
    static String nameProblem(String name) {
        String n = name == null ? "" : name.trim();
        if (n.isEmpty()) return "Scrivi il nome del tunnel";
        if (n.length() > 15) return "WireGuard accetta al massimo 15 caratteri: \"" + n + "\" non può essere il nome di un tunnel";
        if (!NAME.matcher(n).matches()) return "WireGuard accetta solo lettere senza accenti, numeri e _ = + . - : \""
                + n + "\" non può essere il nome di un tunnel";
        return null;
    }

    static boolean installed(Context c) {
        try {
            c.getPackageManager().getPackageInfo(PACKAGE, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    static boolean permissionGranted(Context c) {
        return c.checkSelfPermission(PERMISSION) == PackageManager.PERMISSION_GRANTED;
    }

    static void setTunnel(Context c, String tunnel, boolean up) {
        Intent i = new Intent(up ? ACTION_UP : ACTION_DOWN);
        i.setPackage(PACKAGE);
        i.putExtra("tunnel", tunnel);
        // arriva anche se WireGuard è stato fermato (Forza interruzione)
        i.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);
        c.sendBroadcast(i);
    }
}
