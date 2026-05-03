package com.rk.timetogo.presentation.rewards

import android.graphics.Canvas
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.rk.timetogo.R
import kotlinx.coroutines.launch

class RewardsActivity : AppCompatActivity() {

    private lateinit var vm: RewardsViewModel

    private lateinit var tvTitle: TextView
    private lateinit var tvBalance: TextView
    private lateinit var btnStore: MaterialButton
    private lateinit var btnMyBonuses: MaterialButton
    private lateinit var rvStore: RecyclerView
    private lateinit var rvOwned: RecyclerView
    private lateinit var fabAddReward: FloatingActionButton

    private lateinit var storeAdapter: RewardsStoreAdapter
    private lateinit var bonusesAdapter: MyBonusesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rewards)

        vm = ViewModelProvider(
            this,
            RewardsViewModelFactory(this)
        )[RewardsViewModel::class.java]

        tvTitle = findViewById(R.id.tv_rewards_title)
        tvBalance = findViewById(R.id.tv_rewards_balance)
        btnStore = findViewById(R.id.btn_rewards_store)
        btnMyBonuses = findViewById(R.id.btn_rewards_my)
        rvStore = findViewById(R.id.rv_rewards_store)
        rvOwned = findViewById(R.id.rv_rewards_owned)
        fabAddReward = findViewById(R.id.fab_add_reward)

        setupRecyclerViews()
        setupSwipeToDelete()
        setupClicks()
        observeUiState()
        observeEvents()
        showStoreTab()
    }

    override fun onResume() {
        super.onResume()
        vm.refreshBalance()
    }

    private fun setupRecyclerViews() {
        storeAdapter = RewardsStoreAdapter(
            onBuyClicked = { reward ->
                vm.buyReward(reward)
            }
        )

        bonusesAdapter = MyBonusesAdapter(
            onUseClicked = { ownedReward ->
                vm.useReward(ownedReward)
            }
        )

        rvStore.apply {
            layoutManager = LinearLayoutManager(this@RewardsActivity)
            adapter = storeAdapter
            itemAnimator = null
        }

        rvOwned.apply {
            layoutManager = LinearLayoutManager(this@RewardsActivity)
            adapter = bonusesAdapter
            itemAnimator = null
        }
    }

    private fun setupClicks() {
        btnStore.setOnClickListener { showStoreTab() }
        btnMyBonuses.setOnClickListener { showOwnedTab() }
        fabAddReward.setOnClickListener { showAddRewardDialog() }
    }

    private fun setupSwipeToDelete() {
        val storeSwipeCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val reward = storeAdapter.getItemAt(viewHolder.bindingAdapterPosition)
                if (reward != null) {
                    vm.deleteReward(reward)
                } else {
                    storeAdapter.notifyItemChanged(viewHolder.bindingAdapterPosition)
                }
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                drawSwipeBackground(c, viewHolder, dX)
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }
        }

        val ownedSwipeCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val reward = bonusesAdapter.getItemAt(viewHolder.bindingAdapterPosition)
                if (reward != null) {
                    vm.deleteOwnedReward(reward)
                } else {
                    bonusesAdapter.notifyItemChanged(viewHolder.bindingAdapterPosition)
                }
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                drawSwipeBackground(c, viewHolder, dX)
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }
        }

        ItemTouchHelper(storeSwipeCallback).attachToRecyclerView(rvStore)
        ItemTouchHelper(ownedSwipeCallback).attachToRecyclerView(rvOwned)
    }

    private fun drawSwipeBackground(
        canvas: Canvas,
        viewHolder: RecyclerView.ViewHolder,
        dX: Float
    ) {
        if (dX <= 0f) return

        val itemView = viewHolder.itemView
        val background = ContextCompat.getDrawable(this, R.drawable.bg_swipe_delete)

        background?.setBounds(
            itemView.left,
            itemView.top,
            itemView.left + dX.toInt(),
            itemView.bottom
        )
        background?.draw(canvas)
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.uiState.collect { state ->
                    tvBalance.text = "Баланс: ${state.balanceMinutes} хв"
                    storeAdapter.submitList(state.rewards)
                    bonusesAdapter.submitList(state.ownedRewards)
                }
            }
        }
    }

    private fun observeEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.events.collect { message ->
                    Toast.makeText(this@RewardsActivity, message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun showStoreTab() {
        tvTitle.text = "Обмінник"

        rvStore.visibility = View.VISIBLE
        rvOwned.visibility = View.GONE

        btnStore.isEnabled = false
        btnMyBonuses.isEnabled = true
    }

    private fun showOwnedTab() {
        tvTitle.text = "Мої бонуси"

        rvStore.visibility = View.GONE
        rvOwned.visibility = View.VISIBLE

        btnStore.isEnabled = true
        btnMyBonuses.isEnabled = false
    }

    private fun showAddRewardDialog() {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_add_reward, null)

        val etTitle = view.findViewById<EditText>(R.id.et_reward_title)
        val etPrice = view.findViewById<EditText>(R.id.et_reward_price)

        AlertDialog.Builder(this)
            .setTitle("Додати нагороду")
            .setView(view)
            .setPositiveButton("Зберегти") { _, _ ->
                val title = etTitle.text.toString().trim()
                val price = etPrice.text.toString().toIntOrNull()

                vm.addReward(title, price)
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }
}