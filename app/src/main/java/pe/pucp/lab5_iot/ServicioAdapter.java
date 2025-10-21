package pe.pucp.lab5_iot;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ServicioAdapter extends RecyclerView.Adapter<ServicioAdapter.ServicioViewHolder> {

    private List<Servicio> listaServicios;
    private OnServicioListener listener;

    public interface OnServicioListener {
        void onPagarClick(int position);
        void onEditarClick(int position);
        void onBorrarClick(int position);
    }

    public ServicioAdapter(List<Servicio> listaServicios, OnServicioListener listener) {
        this.listaServicios = listaServicios;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ServicioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_servicio, parent, false);
        return new ServicioViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServicioViewHolder holder, int position) {
        Servicio servicio = listaServicios.get(position);

        holder.textViewNombre.setText(servicio.getNombre());
        holder.textViewMonto.setText(String.format("Monto: S/ %.2f", servicio.getMonto()));

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        String fechaFormateada = sdf.format(new Date(servicio.getFechaVencimiento()));
        holder.textViewFecha.setText("Vence: " + fechaFormateada);

        holder.textViewImportancia.setText("Importancia: " +
                servicio.getImportancia().substring(0, 1).toUpperCase() +
                servicio.getImportancia().substring(1));
    }

    @Override
    public int getItemCount() {
        return listaServicios.size();
    }

    class ServicioViewHolder extends RecyclerView.ViewHolder {
        TextView textViewNombre, textViewMonto, textViewFecha, textViewImportancia;
        Button buttonPagar, buttonEditar, buttonBorrar;

        public ServicioViewHolder(@NonNull View itemView) {
            super(itemView);

            textViewNombre = itemView.findViewById(R.id.textViewNombre);
            textViewMonto = itemView.findViewById(R.id.textViewMonto);
            textViewFecha = itemView.findViewById(R.id.textViewFecha);
            textViewImportancia = itemView.findViewById(R.id.textViewImportancia);
            buttonPagar = itemView.findViewById(R.id.buttonPagar);
            buttonEditar = itemView.findViewById(R.id.buttonEditar);
            buttonBorrar = itemView.findViewById(R.id.buttonBorrar);

            buttonPagar.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPagarClick(getAdapterPosition());
                }
            });

            buttonEditar.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditarClick(getAdapterPosition());
                }
            });

            buttonBorrar.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onBorrarClick(getAdapterPosition());
                }
            });
        }
    }
}