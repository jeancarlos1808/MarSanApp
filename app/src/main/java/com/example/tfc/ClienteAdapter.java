package com.example.tfc;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ClienteAdapter extends RecyclerView.Adapter<ClienteAdapter.ClienteViewHolder> {

    private List<Cliente> listaClientes;
    private OnClienteClickListener listener;

    public interface OnClienteClickListener {
        void onClienteClick(Cliente cliente);
        void onVerDetallesClick(Cliente cliente);
    }

    public ClienteAdapter(List<Cliente> listaClientes, OnClienteClickListener listener) {
        this.listaClientes = listaClientes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ClienteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cliente, parent, false);
        return new ClienteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ClienteViewHolder holder, int position) {
        Cliente cliente = listaClientes.get(position);
        holder.bind(cliente, listener);
    }

    @Override
    public int getItemCount() {
        return listaClientes.size();
    }

    public void actualizarLista(List<Cliente> nuevaLista) {
        listaClientes = nuevaLista;
        notifyDataSetChanged();
    }

    static class ClienteViewHolder extends RecyclerView.ViewHolder {
        private TextView tvNumeroCliente;
        private TextView tvNombreCliente;
        private TextView tvInfoCliente;
        private Button btnAccionCliente;

        public ClienteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNumeroCliente = itemView.findViewById(R.id.tvNumeroCliente);
            tvNombreCliente = itemView.findViewById(R.id.tvNombreCliente);
            tvInfoCliente = itemView.findViewById(R.id.tvInfoCliente);
            btnAccionCliente = itemView.findViewById(R.id.btnAccionCliente);
        }

        public void bind(Cliente cliente, OnClienteClickListener listener) {
            tvNumeroCliente.setText(String.valueOf(cliente.getId()));

            tvNombreCliente.setText(cliente.getNombre());

            String info = "DNI: " + cliente.getDni() +
                    " | Tareas: " + cliente.getTotalTareas() +
                    " (P: " + cliente.getTareasPendientes() +
                    ", C: " + cliente.getTareasCompletadas() + ")";
            tvInfoCliente.setText(info);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onClienteClick(cliente);
                }
            });

            btnAccionCliente.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onVerDetallesClick(cliente);
                }
            });
        }
    }
}