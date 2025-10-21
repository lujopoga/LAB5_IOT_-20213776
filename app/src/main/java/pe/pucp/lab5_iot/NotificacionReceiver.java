package pe.pucp.lab5_iot;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import androidx.core.app.NotificationCompat;

public class NotificacionReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String servicioNombre = intent.getStringExtra("SERVICIO_NOMBRE");
        double servicioMonto = intent.getDoubleExtra("SERVICIO_MONTO", 0);
        String importancia = intent.getStringExtra("IMPORTANCIA");
        int notificacionId = intent.getIntExtra("NOTIFICACION_ID", 0);

        Intent intentApp = new Intent(context, MainActivity.class);
        intentApp.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intentApp,
                PendingIntent.FLAG_IMMUTABLE
        );

        String channelId = obtenerCanalPorImportancia(importancia);


        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Recordatorio de Pago")
                .setContentText(servicioNombre + " - S/ " + String.format("%.2f", servicioMonto))
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText("El servicio " + servicioNombre + " vence mañana. Monto: S/ " +
                                String.format("%.2f", servicioMonto)))
                .setPriority(obtenerPrioridadPorImportancia(importancia))
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);


        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.notify(notificacionId, builder.build());
    }

    private String obtenerCanalPorImportancia(String importancia) {
        switch (importancia.toLowerCase()) {
            case "alta":
                return "canal_alta";
            case "media":
                return "canal_media";
            case "baja":
                return "canal_baja";
            default:
                return "canal_media";
        }
    }

    private int obtenerPrioridadPorImportancia(String importancia) {
        switch (importancia.toLowerCase()) {
            case "alta":
                return NotificationCompat.PRIORITY_HIGH;
            case "media":
                return NotificationCompat.PRIORITY_DEFAULT;
            case "baja":
                return NotificationCompat.PRIORITY_LOW;
            default:
                return NotificationCompat.PRIORITY_DEFAULT;
        }
    }
}