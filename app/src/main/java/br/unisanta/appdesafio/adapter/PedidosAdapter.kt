package br.unisanta.appdesafio.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import br.unisanta.appdesafio.databinding.PedidoItemBinding
import br.unisanta.appdesafio.model.Pedido
import com.google.firebase.firestore.FirebaseFirestore

class PedidosAdapter(private val listaPedido: List<Pedido>) :
    RecyclerView.Adapter<PedidosAdapter.PedidoViewHolder>() {

    private val db = FirebaseFirestore.getInstance()

    inner class PedidoViewHolder(val binding: PedidoItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(pedido: Pedido) {

            // Preenche a descrição
            binding.txvDescricaoDetalhe.text = pedido.descricao

            // Seleciona automaticamente o chip correto
            when (pedido.status) {
                "Pendente" -> binding.chipPendente.isChecked = true
                "Em Preparo" -> binding.chipPreparando.isChecked = true
                "Pronto para Entrega" -> binding.chipProntoEntrega.isChecked = true
                "Entregue" -> binding.chipEntregue.isChecked = true
            }

            // BOTÃO DE SALVAR STATUS
            binding.btnSalvarStatus.setOnClickListener {

                // Determina o novo status pelo chip selecionado
                val novoStatus = when {
                    binding.chipPendente.isChecked -> "Pendente"
                    binding.chipPreparando.isChecked -> "Em Preparo"
                    binding.chipProntoEntrega.isChecked -> "Pronto para Entrega"
                    binding.chipEntregue.isChecked -> "Entregue"
                    else -> pedido.status
                }

                // Atualiza no Firestore
                pedido.id?.let { id ->
                    db.collection("pedido")
                        .document(id)
                        .update("status", novoStatus)
                        .addOnSuccessListener {
                            // Atualiza o objeto local
                            pedido.status = novoStatus
                        }
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PedidoViewHolder {
        val binding = PedidoItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PedidoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PedidoViewHolder, position: Int) {
        holder.bind(listaPedido[position])
    }

    override fun getItemCount() = listaPedido.size
}
