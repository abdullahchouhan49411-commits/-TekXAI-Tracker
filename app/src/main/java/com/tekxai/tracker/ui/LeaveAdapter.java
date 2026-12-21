
package com.tekxai.tracker.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.tekxai.tracker.R;
import com.tekxai.tracker.model.Leave;
import com.tekxai.tracker.util.TimeUtils;

import java.util.List;

public class LeaveAdapter
        extends RecyclerView.Adapter<LeaveAdapter.VH> {

    public interface OnDecision {
        void onDecision(Leave leave, boolean approve);
    }

    private final List<Leave> items;
    private final boolean adminMode;
    private final OnDecision listener;
    private final OnEmployeeAction employeeAction;

    public interface OnEmployeeAction {
        void onEdit(Leave leave);
        void onDelete(Leave leave);
    }

    public LeaveAdapter(List<Leave> items, boolean adminMode, OnDecision listener,
                        OnEmployeeAction employeeAction) {
        this.items = items;
        this.adminMode = adminMode;
        this.listener = listener;
        this.employeeAction = employeeAction;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_leave, parent, false);

        return new VH(v);
    }

    @Override
    public void onBindViewHolder(
            @NonNull VH h,
            int position
    ) {
        Leave l = items.get(position);

        h.title.setText(
                adminMode
                        ? l.userName + " • " + l.type
                        : l.type
        );

        long days = l.days();

        h.dates.setText(
                TimeUtils.formatDay(l.startDate)
                        + " – "
                        + TimeUtils.formatDay(l.endDate)
                        + " (" + days
                        + (days == 1 ? " day)" : " days)")
        );

        h.reason.setText(l.reason);

        int color;

        if (Leave.APPROVED.equals(l.status)) {
            color = R.color.success;
        } else if (Leave.REJECTED.equals(l.status)) {
            color = R.color.danger;
        } else {
            color = R.color.warning;
        }

        h.status.setText(l.status);

        h.status.setTextColor(
                ContextCompat.getColor(
                        h.itemView.getContext(),
                        color
                )
        );

        boolean pending = Leave.PENDING.equals(l.status);
        boolean showActions = adminMode && pending;
        boolean showEmployeeActions = !adminMode && pending;
        h.employeeActions.setVisibility(showEmployeeActions ? View.VISIBLE : View.GONE);
        h.edit.setOnClickListener(v -> {
            if (employeeAction != null) employeeAction.onEdit(l);
        });
        h.delete.setOnClickListener(v -> {
            if (employeeAction != null) employeeAction.onDelete(l);
        });

        h.actions.setVisibility(
                showActions ? View.VISIBLE : View.GONE
        );

        h.approve.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDecision(l, true);
            }
        });

        h.reject.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDecision(l, false);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {

        final TextView title;
        final TextView dates;
        final TextView reason;
        final TextView status;

        final View actions;
        final View employeeActions;
        final View edit;
        final View delete;
        final View approve;
        final View reject;

        VH(@NonNull View v) {
            super(v);

            title = v.findViewById(R.id.tvTitle);
            dates = v.findViewById(R.id.tvDates);
            reason = v.findViewById(R.id.tvReason);
            status = v.findViewById(R.id.tvStatus);

            actions = v.findViewById(R.id.actions);
            employeeActions = v.findViewById(R.id.employeeActions);
            edit = v.findViewById(R.id.btnEdit);
            delete = v.findViewById(R.id.btnDelete);
            approve = v.findViewById(R.id.btnApprove);
            reject = v.findViewById(R.id.btnReject);
        }
    }
}
