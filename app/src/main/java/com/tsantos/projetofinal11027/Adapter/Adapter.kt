package com.tsantos.projetofinal11027.Adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.tsantos.projetofinal11027.R
import com.tsantos.projetofinal11027.model.Servicos
import com.tsantos.projetofinal11027.view.DescricaoView

class ServicosAdapter(val lista: ArrayList<Servicos>): RecyclerView.Adapter<ServicosAdapter.ServicosViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ServicosViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.recycler_layer, parent, false)
        return ServicosViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ServicosViewHolder,
        position: Int
    ) {
        val servico = lista[position]

        holder.categoria.text = servico.categoria
        holder.servico.text = servico.servico
        holder.preco.text = servico.preco.toString()




        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, DescricaoView::class.java)

            intent.putExtra("id", servico.id)
            intent.putExtra("servico", servico.servico)
            intent.putExtra("categoria", servico.categoria)
            intent.putExtra("descricao", servico.descricao)
            intent.putExtra("preco", servico.preco.toString())

            context.startActivity(intent)
        }

    }

    override fun getItemCount(): Int {
        return lista.size

    }

    class ServicosViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val categoria = itemView.findViewById<TextView>(R.id.lbnCategoria)
        val servico = itemView.findViewById<TextView>(R.id.lbnServico)
        val preco = itemView.findViewById<TextView>(R.id.lbnPreco)


    }
}