package com.example.hoshi.ui.fragment

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hoshi.DetailActivity
import com.example.hoshi.databinding.FragmentAnimeListBinding
import com.example.hoshi.ui.adapter.AnimeAdapter
import com.example.hoshi.ui.viewmodel.MainViewModel

/**
 * Main screen ("Explore Anime"): most popular anime + real-time search.
 *
 * Responsibilities (VIEW only):
 *  1. Inflate the layout with ViewBinding.
 *  2. Set up the RecyclerView.
 *  3. Send every typed letter to the ViewModel (it decides when to search).
 *  4. Observe the ViewModel's LiveData and show it on screen.
 */
class AnimeListFragment : Fragment() {

    // ViewBinding in Fragments: set to null in onDestroyView to avoid memory leaks.
    private var _binding: FragmentAnimeListBinding? = null
    private val binding get() = _binding!!

    // activityViewModels(): ViewModel tied to the Activity, shared with FavoritesFragment.
    private val viewModel: MainViewModel by activityViewModels()

    private lateinit var adapter: AnimeAdapter

    /** Inflates fragment_anime_list.xml. */
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAnimeListBinding.inflate(inflater, container, false)
        return binding.root
    }

    /** The view already exists: set everything up. */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearch()
        observeViewModel()
    }

    /** Creates the adapter and connects it to the RecyclerView. Tapping an anime opens its detail. */
    private fun setupRecyclerView() {
        adapter = AnimeAdapter { anime ->
            startActivity(DetailActivity.newIntent(requireContext(), anime.id))
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
    }

    /** Real-time search: every change in the text is sent to the ViewModel. */
    private fun setupSearch() {
        binding.etSearch.doOnTextChanged { text, _, _, _ ->
            viewModel.onSearchTextChanged(text.toString())
        }

        // Keyboard "search" key: the search is already done, so we only hide the keyboard.
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard()
                true
            } else {
                false
            }
        }
    }

    /** Observes the ViewModel: every time a LiveData changes, the screen is updated. */
    private fun observeViewModel() {
        viewModel.animeList.observe(viewLifecycleOwner) { animeList ->
            adapter.submitList(animeList)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.isVisible = isLoading
        }

        viewModel.message.observe(viewLifecycleOwner) { message ->
            binding.tvMessage.isVisible = message != null
            binding.tvMessage.text = message
        }
    }

    /** Closes the on-screen keyboard. */
    private fun hideKeyboard() {
        val inputManager = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        inputManager.hideSoftInputFromWindow(binding.etSearch.windowToken, 0)
        binding.etSearch.clearFocus()
    }

    /**
     * In Fragments the view can be destroyed while the Fragment is still alive.
     * The binding points to the views, so we clear it to avoid keeping them in memory.
     */
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
