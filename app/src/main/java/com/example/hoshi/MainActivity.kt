package com.example.hoshi

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.hoshi.databinding.ActivityMainBinding
import com.example.hoshi.ui.fragment.AnimeListFragment
import com.example.hoshi.ui.fragment.FavoritesFragment

/**
 * Container Activity. It only handles NAVIGATION:
 * it hosts the two Fragments in the FragmentContainerView and switches them with the BottomNavigationView
 * ("Explore Anime" / "Favorites"). It has no business logic: that lives in the ViewModel.
 *
 * The Fragments are added only once and then shown/hidden (show/hide),
 * so the search text and scroll position are kept when switching tabs.
 */
class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG_EXPLORE = "tag_explore"
        private const val TAG_FAVORITES = "tag_favorites"
    }

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Edge to edge with light icons in the system bars (the app background is dark).
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        binding = ActivityMainBinding.inflate(layoutInflater) // Inflates activity_main.xml with ViewBinding
        setContentView(binding.root)

        applyWindowInsets()
        setupBottomNavigation()

        // First launch: show the explore screen. (On rotation, the FragmentManager restores the Fragments by itself.)
        if (savedInstanceState == null) {
            showFragment(TAG_EXPLORE)
        }
    }

    /** Connects the bottom bar buttons with the Fragments. */
    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_explore -> showFragment(TAG_EXPLORE)
                R.id.nav_favorites -> showFragment(TAG_FAVORITES)
            }
            true
        }
        // Tapping the current tab again does nothing.
        binding.bottomNavigation.setOnItemReselectedListener { }
    }

    /** Hides every Fragment and shows the requested one (creating it the first time). */
    private fun showFragment(tag: String) {
        val fragmentManager = supportFragmentManager
        val transaction = fragmentManager.beginTransaction()

        fragmentManager.fragments.forEach { transaction.hide(it) }

        val existing = fragmentManager.findFragmentByTag(tag)
        if (existing != null) {
            transaction.show(existing)
        } else {
            // Adds the Fragment to the container and saves it under this tag to find it later.
            transaction.add(R.id.fragmentContainer, createFragment(tag), tag)
        }
        transaction.commit()
    }

    /** Creates the Fragment that matches each tag. */
    private fun createFragment(tag: String): Fragment = when (tag) {
        TAG_FAVORITES -> FavoritesFragment()
        else -> AnimeListFragment()
    }

    /**
     * Since Android 15 the app is drawn edge to edge (behind the status and navigation bars).
     * We add padding with the size of those bars so the content isn't hidden under them.
     * CONSUMED: the children (e.g. the BottomNavigationView) don't add that padding again.
     */
    private fun applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsetsCompat.CONSUMED
        }
    }
}
