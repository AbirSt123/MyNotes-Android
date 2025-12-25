package com.example.gestionnotes.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.gestionnotes.R;
import com.example.gestionnotes.models.Note;

import java.util.List;

public class NoteAdapter extends BaseAdapter {
    private Context context;
    private List<Note> notes;
    private LayoutInflater inflater;

    public NoteAdapter(Context context, List<Note> notes) {
        this.context = context;
        this.notes = notes;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return notes.size();
    }

    @Override
    public Object getItem(int position) {
        return notes.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_note, parent, false);
            holder = new ViewHolder();
            holder.tvNom = convertView.findViewById(R.id.tvNom);
            holder.tvDate = convertView.findViewById(R.id.tvDate);
            holder.tvPriorite = convertView.findViewById(R.id.tvPriorite);
            holder.viewPriorityIndicator = convertView.findViewById(R.id.viewPriorityIndicator);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Note note = notes.get(position);
        holder.tvNom.setText(note.getNom());
        holder.tvDate.setText(note.getDate());
        holder.tvPriorite.setText(note.getPriorite());
        holder.viewPriorityIndicator.setBackgroundColor(note.getPriorityColor());

        return convertView;
    }

    static class ViewHolder {
        TextView tvNom;
        TextView tvDate;
        TextView tvPriorite;
        View viewPriorityIndicator;
    }

    public void updateNotes(List<Note> newNotes) {
        this.notes = newNotes;
        notifyDataSetChanged();
    }
}