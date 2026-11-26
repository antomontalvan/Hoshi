package com.example.hoshi.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hoshi.DetailActivity
import com.example.hoshi.databinding.FragmentFavoritesBinding
import com.example.hoshi.ui.adapter.AnimeAdapter
import com.example.hoshi.ui.viewmodel.MainViewModel

/**
 * "Favorites" screen: anime saved in SQLite. Works without internet.
 *
 * Reuses the same AnimeAdapter as the main screen.
 * Tapping an anime opens the detail, which reads it from SQLite (offline).
 */
class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!

    // Same ViewModel as AnimeListFragment (it belongs to the Activity).
    private val viewModel: MainViewModel by activityViewModels()

    private lateinit var adapter: AnimeAdapter

    /** Inflates fragment_favorites.xml. */
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    /** The view already exists: set up the list and start observing. */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeViewModel()
    }

    /**
     * Favorites are saved or removed on ANOTHER screen (DetailActivity),
     * so the list is reloaded every time this screen becomes visible again.
     * onResume: when coming back from DetailActivity.
     */
    override fun onResume() {
        super.onResume()
        viewModel.loadFavorites()
    }

    /** onHiddenChanged: when switching tabs (with show/hide the Fragment doesn't go through onResume). */
    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden) viewModel.loadFavorites()
    }

    /** Creates the adapter and connects it to the RecyclerView. Tapping an anime opens its detail. */
    private fun setupRecyclerView() {
        adapter = AnimeAdapter { anime ->
            startActivity(DetailActivity.newIntent(requireContext(), anime.id))
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
    }

    /** Shows the saved anime, or the "empty" message if there are none. */
    private fun observeViewModel() {
        viewModel.favorites.observe(viewLifecycleOwner) { favorites ->
            adapter.submitList(favorites)
            binding.tvEmpty.isVisible = favorites.isEmpty()
        }
    }

    /** Clears the binding when the view is destroyed (avoids memory leaks). */
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
