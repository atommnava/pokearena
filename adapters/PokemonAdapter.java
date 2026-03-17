package com.example.pokearena.adapters;

import android.content.Context;
import android.view.*;
import android.widget.*;

import com.example.pokearena.R;
import com.squareup.picasso.Picasso;
import java.util.ArrayList;

public class PokemonAdapter extends BaseAdapter {

    Context context;
    ArrayList<Integer> lista;

    public PokemonAdapter(Context context, ArrayList<Integer> lista) {
        this.context = context;
        this.lista = lista;
    }

    @Override
    public int getCount() {
        return lista.size();
    }

    @Override
    public Object getItem(int position) {
        return lista.get(position);
    }

    @Override
    public long getItemId(int position) {
        return lista.get(position);
    }

    @Override
    public View getView(int position, View view, ViewGroup parent) {

        if(view == null){

            LayoutInflater inflater = LayoutInflater.from(context);
            view = inflater.inflate(R.layout.pokemon_item, parent, false);

        }

        ImageView img = view.findViewById(R.id.imgPokemon);
        TextView txt = view.findViewById(R.id.txtId);

        int id = lista.get(position);

        txt.setText("Pokemon #" + id);

        String url = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/" + id + ".png";

        Picasso.get().load(url).into(img);

        return view;
    }
}