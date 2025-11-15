package dika_dandika.mobprog.todolist.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import dika_dandika.mobprog.todolist.R;
import dika_dandika.mobprog.todolist.model.Todo;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.VH> {

    private final List<Todo> items;
    private final OnItemInteractionListener listener;

    public interface OnItemInteractionListener {
        void onEditClicked(Todo todo);
        void onDeleteClicked(Todo todo);
        void onToggleStatusClicked(Todo todo);
    }

    public TodoAdapter(List<Todo> items, OnItemInteractionListener listener) {
        this.items = items;
        this.listener = listener;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvIsComplete;
        Button btnActionView;

        VH(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvIsComplete = itemView.findViewById(R.id.tvIsCompleted);
            btnActionView = itemView.findViewById(R.id.btnActionView);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.activity_todo_list, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final Todo t = items.get(position);
        h.tvTitle.setText(t.title);
        h.tvIsComplete.setText(t.isCompleted ? "Yes" : "No");
        h.btnActionView.setOnClickListener(v -> {
            Context context = v.getContext();
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            LayoutInflater inflater = LayoutInflater.from(context);
            View dialogView = inflater.inflate(R.layout.dialog_todo_details, null);
            builder.setView(dialogView);

            TextView title = dialogView.findViewById(R.id.dialog_todo_title);
            TextView description = dialogView.findViewById(R.id.dialog_todo_description);
            TextView status = dialogView.findViewById(R.id.dialog_todo_status);
            Button btnEdit = dialogView.findViewById(R.id.dialog_btn_edit);
            Button btnDelete = dialogView.findViewById(R.id.dialog_btn_delete);
            Button btnToggleComplete = dialogView.findViewById(R.id.dialog_btn_toggle_complete);

            title.setText(t.title);
            description.setText(t.description);
            status.setText("Status: " + (t.isCompleted ? "Completed" : "Not Completed"));
            btnToggleComplete.setText(t.isCompleted ? "Mark as Not Completed" : "Mark as Completed");

            final AlertDialog dialog = builder.create();

            btnEdit.setOnClickListener(v1 -> {
                if (listener != null) listener.onEditClicked(t);
                dialog.dismiss();
            });

            btnDelete.setOnClickListener(v1 -> {
                if (listener != null) listener.onDeleteClicked(t);
                dialog.dismiss();
            });

            btnToggleComplete.setOnClickListener(v1 -> {
                if (listener != null) listener.onToggleStatusClicked(t);
                dialog.dismiss();
            });

            dialog.show();
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}
