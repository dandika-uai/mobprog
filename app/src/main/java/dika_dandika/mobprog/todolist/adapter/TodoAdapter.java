package dika_dandika.mobprog.todolist.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

import dika_dandika.mobprog.todolist.R;
import dika_dandika.mobprog.todolist.model.Todo;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.VH> {

    private final List<Todo> items;

    public TodoAdapter(List<Todo> items) {
        this.items = items;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDesc, tvDone;

        VH(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDesc  = itemView.findViewById(R.id.tvDesc);
            tvDone  = itemView.findViewById(R.id.tvDone);
        }
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.activity_todo_list, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Todo t = items.get(position);
        h.tvTitle.setText(t.title);
        h.tvDesc.setText(t.description);
        h.tvDone.setText(t.isCompleted ? "Yes" : "No");
    }

    @Override
    public int getItemCount() { return items.size(); }
}
