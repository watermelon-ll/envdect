package com.watermelon.envdect.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.watermelon.envdect.R;
import com.watermelon.envdect.detector.DetectionResult;
import java.util.List;

/**
 * 检测结果适配器
 */
public class DetectionResultAdapter extends RecyclerView.Adapter<DetectionResultAdapter.ViewHolder> {
    private List<DetectionResult> results;
    private OnItemClickListener onItemClickListener;

    public DetectionResultAdapter(List<DetectionResult> results) {
        this.results = results;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_detection_result, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DetectionResult result = results.get(position);
        
        holder.tvName.setText(result.getName());
        holder.tvDescription.setText(result.getDescription());
        holder.tvDetails.setText(result.getDetails());
        
        // 设置状态图标和颜色
        if (result.getName().equals("设备信息")) {
            // 设备信息不显示异常状态，使用信息图标
            holder.ivStatus.setImageResource(R.drawable.ic_info);
            holder.cardView.setCardBackgroundColor(
                holder.itemView.getContext().getColor(R.color.card_info));
        } else if (result.isAbnormal()) {
            holder.ivStatus.setImageResource(R.drawable.ic_warning);
            holder.cardView.setCardBackgroundColor(
                holder.itemView.getContext().getColor(R.color.card_warning));
        } else {
            holder.ivStatus.setImageResource(R.drawable.ic_check);
            holder.cardView.setCardBackgroundColor(
                holder.itemView.getContext().getColor(R.color.card_normal));
        }
        
        // 设置点击事件
        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(result, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return results.size();
    }

    public void updateResults(List<DetectionResult> newResults) {
        this.results = newResults;
        notifyDataSetChanged();
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    public interface OnItemClickListener {
        void onItemClick(DetectionResult result, int position);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        ImageView ivStatus;
        TextView tvName;
        TextView tvDescription;
        TextView tvDetails;

        ViewHolder(View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            ivStatus = itemView.findViewById(R.id.ivStatus);
            tvName = itemView.findViewById(R.id.tvName);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvDetails = itemView.findViewById(R.id.tvDetails);
        }
    }
}
