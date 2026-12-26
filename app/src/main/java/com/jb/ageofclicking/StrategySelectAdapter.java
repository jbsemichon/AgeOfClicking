package com.jb.ageofclicking;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.jb.ageofclicking.Strategies.AllSkillsStrategy;

import lombok.Getter;

public class StrategySelectAdapter extends RecyclerView.Adapter<StrategySelectAdapter.ViewHolder> {

    private final StrategyDetails[] availableStrategies;

    private final ClickerService clickerService;

    /**
     * Provides a reference to the type of views we are creating (custom ViewHolders)
     */
    public static final class ViewHolder extends RecyclerView.ViewHolder {

        @Getter
        private final MaterialCardView cardView;

        public ViewHolder(View view) {
            super(view);
            cardView = view.findViewById(R.id.strategySelectCard);
        }

    }

    public StrategySelectAdapter(ClickerService clickerService, StrategyDetails[] availableStrategies) {
        this.clickerService = clickerService;
        this.availableStrategies = availableStrategies;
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
    public StrategySelectAdapter.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {
        View view = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.strategy_select_card, viewGroup, false);
        return new StrategySelectAdapter.ViewHolder(view);
    }

    /**
     * Replace the content of a view. Invoked by the layout manager.
     *
     * @param viewHolder The ViewHolder which should be updated to represent the contents of the
     *        item at the given position in the data set.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(StrategySelectAdapter.ViewHolder viewHolder, final int position) {
        StrategyDetails strategyDetails = availableStrategies[position];
        TextView titleView = viewHolder.getCardView().findViewById(R.id.strategySelectTitle);
        titleView.setText(strategyDetails.title());

        ImageView iconView = viewHolder.getCardView().findViewById(R.id.strategySelectIcon);
        iconView.setImageResource(strategyDetails.iconId());

        viewHolder.getCardView().setOnClickListener(
            (View view) -> clickerService.startStrategy(view, strategyDetails.factory().create(clickerService))
        );
    }

    @Override
    public int getItemCount() {
        return availableStrategies.length;
    }

}
