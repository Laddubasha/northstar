package com.laddubasha.northstar;

import android.app.Activity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.IntentSenderRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.google.android.gms.auth.GoogleAuthUtil;
import com.google.android.gms.auth.api.identity.AuthorizationRequest;
import com.google.android.gms.auth.api.identity.AuthorizationResult;
import com.google.android.gms.auth.api.identity.Identity;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.Scope;
import java.util.Arrays;
import java.util.List;

/**
 * Google Drive access for Northstar sync. Uses Google's Authorization API:
 * the first call shows Google's account and permission screen, later calls
 * return a fresh access token silently.
 */
@CapacitorPlugin(name = "GoogleAuth")
public class GoogleAuthPlugin extends Plugin {

    private static final List<Scope> SCOPES = Arrays.asList(
        new Scope("https://www.googleapis.com/auth/drive.appdata"),
        new Scope("https://www.googleapis.com/auth/drive.file")
    );

    private ActivityResultLauncher<IntentSenderRequest> launcher;
    private PluginCall waiting;

    @Override
    public void load() {
        launcher = getActivity().registerForActivityResult(new ActivityResultContracts.StartIntentSenderForResult(), result -> {
            PluginCall call = waiting;
            waiting = null;
            if (call == null) return;
            if (result.getResultCode() != Activity.RESULT_OK || result.getData() == null) {
                call.reject("Sign-in cancelled", "CANCELLED");
                return;
            }
            try {
                AuthorizationResult r = Identity.getAuthorizationClient(getActivity()).getAuthorizationResultFromIntent(result.getData());
                send(call, r);
            } catch (ApiException e) {
                call.reject("Google error " + e.getStatusCode(), "ERR_" + e.getStatusCode());
            }
        });
    }

    @PluginMethod
    public void authorize(PluginCall call) {
        final boolean interactive = Boolean.TRUE.equals(call.getBoolean("interactive", false));
        AuthorizationRequest req = AuthorizationRequest.builder().setRequestedScopes(SCOPES).build();
        Identity.getAuthorizationClient(getActivity())
            .authorize(req)
            .addOnSuccessListener(r -> {
                if (r.hasResolution()) {
                    if (!interactive || r.getPendingIntent() == null) {
                        call.reject("Needs the user to confirm", "NEEDS_UI");
                        return;
                    }
                    if (waiting != null) waiting.reject("Superseded", "CANCELLED");
                    waiting = call;
                    try {
                        launcher.launch(new IntentSenderRequest.Builder(r.getPendingIntent().getIntentSender()).build());
                    } catch (Exception e) {
                        waiting = null;
                        call.reject(String.valueOf(e.getMessage()), "ERR");
                    }
                } else {
                    send(call, r);
                }
            })
            .addOnFailureListener(e -> {
                String code = (e instanceof ApiException) ? "ERR_" + ((ApiException) e).getStatusCode() : "ERR";
                call.reject(String.valueOf(e.getMessage()), code);
            });
    }

    private void send(PluginCall call, AuthorizationResult r) {
        if (r.getAccessToken() == null) {
            call.reject("No access token", "ERR");
            return;
        }
        JSObject o = new JSObject();
        o.put("accessToken", r.getAccessToken());
        call.resolve(o);
    }

    /** Forget a cached token (e.g. after Google rejected it) so the next authorize() fetches a new one. */
    @PluginMethod
    public void clearToken(PluginCall call) {
        final String t = call.getString("token");
        if (t == null) {
            call.resolve();
            return;
        }
        new Thread(() -> {
            try {
                GoogleAuthUtil.clearToken(getContext(), t);
            } catch (Exception ignored) {}
            call.resolve();
        }).start();
    }
}
