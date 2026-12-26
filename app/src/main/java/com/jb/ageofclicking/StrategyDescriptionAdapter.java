package com.jb.ageofclicking;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import lombok.Getter;

public class StrategyDescriptionAdapter extends RecyclerView.Adapter<StrategyDescriptionAdapter.ViewHolder> {

    private final StrategyDetails[] strategyDetails;

    /**
     * Provides a reference to the type of views we are creating (custom ViewHolders)
     */
    public static final class ViewHolder extends RecyclerView.ViewHolder {

        @Getter
        private final MaterialCardView cardView;

        public ViewHolder(View view) {
            super(view);
            cardView = view.findViewById(R.id.strategyCard);
        }

    }

    public StrategyDescriptionAdapter(StrategyDetails[] strategyDetails) {
        this.strategyDetails = strategyDetails;
    }

    /**
     * Create new views. Invoked by the layout manager.
     * @param viewGroup The ViewGroup into which the new View will be added after it is bound to
     *               an adapter position.
     * @param viewType The view type of the new View.
     *
     * @return A new (unpopulated) strategy card view.
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {
        View view = LayoutInflater.from(viewGroup.getContext())
            .inflate(R.layout.strategy_description_card, viewGroup, false);
        return new ViewHolder(view);
    }

    /**
     * Replace the content of a view. Invoked by the layout manager.
     *
     * @param viewHolder The ViewHolder which should be updated to represent the contents of the
     *        item at the given position in the data set.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(ViewHolder viewHolder, final int position) {
        TextView titleView = viewHolder.getCardView().findViewById(R.id.strategyTitle);
        titleView.setText(strategyDetails[position].title());

        TextView descriptionView = viewHolder.getCardView().findViewById(R.id.strategyDescription);
        descriptionView.setText(strategyDetails[position].description());

        ImageView iconView = viewHolder.getCardView().findViewById(R.id.strategyIcon);
        iconView.setImageResource(strategyDetails[position].iconId());
    }

    @Override
    public int getItemCount() {
        return strategyDetails.length;
    }
}
