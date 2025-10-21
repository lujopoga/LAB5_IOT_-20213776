package pe.pucp.lab5_iot;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistorialAdapter extends RecyclerView.Adapter<HistorialAdapter.HistorialViewHolder> {

    private List<PagoHistorial> listaHistorial;

    public HistorialAdapter(List<PagoHistorial> listaHistorial) {
        this.listaHistorial = listaHistorial;
    }

    @NonNull
    @Override
    public HistorialViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_historial, parent, false);
        return new HistorialViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistorialViewHolder holder, int position) {
        PagoHistorial pago = listaHistorial.get(position);

        holder.textViewNombreServicio.setText(pago.getNombreServicio());
        holder.textViewMontoPagado.setText(String.format("Monto pagado: S/ %.2f", pago.getMontoPagado()));

        if (pago.getDiasAnticipacion() > 0) {
            holder.textViewAnticipacion.setText("Pagado " + pago.getDiasAnticipacion() +
                    (pago.getDiasAnticipacion() == 1 ? " día antes" : " días antes"));
        } else if (pago.getDiasAnticipacion() == 0) {
            holder.textViewAnticipacion.setText("Pagado el mismo día de vencimiento");
        } else {
            holder.textViewAnticipacion.setText("Pagado " + Math.abs(pago.getDiasAnticipacion()) +
                    (Math.abs(pago.getDiasAnticipacion()) == 1 ? " día después" : " días después"));
        }

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        holder.textViewFechaPago.setText("Fecha de pago: " + sdf.format(new Date(pago.getFechaPago())));
    }

    @Override
    public int getItemCount() {
        return listaHistorial.size();
    }

    class HistorialViewHolder extends RecyclerView.ViewHolder {
        TextView textViewNombreServicio, textViewMontoPagado, textViewAnticipacion, textViewFechaPago;

        public HistorialViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewNombreServicio = itemView.findViewById(R.id.textViewNombreServicio);
            textViewMontoPagado = itemView.findViewById(R.id.textViewMontoPagado);
            textViewAnticipacion = itemView.findViewById(R.id.textViewAnticipacion);
            textViewFechaPago = itemView.findViewById(R.id.textViewFechaPago);
        }
    }
}