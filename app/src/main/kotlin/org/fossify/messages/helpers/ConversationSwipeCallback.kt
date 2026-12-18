package org.fossify.messages.helpers

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.appcompat.content.res.AppCompatResources
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import org.fossify.commons.extensions.getProperPrimaryColor
import org.fossify.messages.R
import org.fossify.messages.extensions.config

class ConversationSwipeCallback(
    private val context: Context,
    private val isSwipeAllowed: () -> Boolean,
    private val onSwiped: (position: Int, action: Int) -> Unit,
) : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {

    private val deleteColor = Color.parseColor("#E53935")

    override fun getSwipeDirs(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
    ): Int {
        if (!isSwipeAllowed()) {
            return 0
        }

        var directions = 0
        if (actionFor(ItemTouchHelper.RIGHT) != SWIPE_ACTION_NONE) {
            directions = directions or ItemTouchHelper.RIGHT
        }
        if (actionFor(ItemTouchHelper.LEFT) != SWIPE_ACTION_NONE) {
            directions = directions or ItemTouchHelper.LEFT
        }
        return directions
    }

    override fun onMove(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        target: RecyclerView.ViewHolder,
    ) = false

    override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
        val position = viewHolder.bindingAdapterPosition
        if (position != RecyclerView.NO_POSITION) {
            onSwiped(position, actionFor(direction))
        }
    }

    override fun onChildDraw(
        c: Canvas,
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        dX: Float,
        dY: Float,
        actionState: Int,
        isCurrentlyActive: Boolean,
    ) {
        if (dX != 0f) {
            drawSwipeBackground(c, viewHolder.itemView, dX)
        }
        super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
    }

    private fun drawSwipeBackground(canvas: Canvas, itemView: android.view.View, dX: Float) {
        val direction = if (dX > 0) ItemTouchHelper.RIGHT else ItemTouchHelper.LEFT
        val action = actionFor(direction)
        val background = ColorDrawable(
            if (action == SWIPE_ACTION_DELETE) deleteColor else context.getProperPrimaryColor()
        )
        val iconRes = if (action == SWIPE_ACTION_DELETE) {
            org.fossify.commons.R.drawable.ic_delete_vector
        } else {
            R.drawable.ic_archive_vector
        }

        if (dX > 0) {
            background.setBounds(itemView.left, itemView.top, itemView.left + dX.toInt(), itemView.bottom)
        } else {
            background.setBounds(itemView.right + dX.toInt(), itemView.top, itemView.right, itemView.bottom)
        }
        background.draw(canvas)

        val icon = AppCompatResources.getDrawable(context, iconRes)?.mutate() ?: return
        icon.setTint(Color.WHITE)
        val margin = (itemView.height - icon.intrinsicHeight) / 2
        val iconTop = itemView.top + margin
        val iconBottom = iconTop + icon.intrinsicHeight
        if (dX > 0) {
            val iconLeft = itemView.left + margin
            icon.setBounds(iconLeft, iconTop, iconLeft + icon.intrinsicWidth, iconBottom)
        } else {
            val iconRight = itemView.right - margin
            icon.setBounds(iconRight - icon.intrinsicWidth, iconTop, iconRight, iconBottom)
        }
        canvas.save()
        canvas.clipRect(background.bounds)
        icon.draw(canvas)
        canvas.restore()
    }

    private fun actionFor(direction: Int): Int {
        val configured = if (direction == ItemTouchHelper.RIGHT) {
            context.config.swipeRightAction
        } else {
            context.config.swipeLeftAction
        }
        return if (configured == SWIPE_ACTION_ARCHIVE && !context.config.isArchiveAvailable) {
            SWIPE_ACTION_NONE
        } else {
            configured
        }
    }
}
