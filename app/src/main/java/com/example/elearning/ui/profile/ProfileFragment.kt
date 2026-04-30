package com.example.elearning.ui.profile

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.elearning.R
import com.example.elearning.data.PortalRepositoryProvider
import com.example.elearning.databinding.FragmentProfileBinding
import com.example.elearning.ui.common.applyBadgeStyle
import com.example.elearning.ui.common.inflate
import com.example.elearning.ui.common.navigateSingleTop
import com.example.elearning.ui.common.showEmptyState

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val repository = PortalRepositoryProvider.repository

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentProfileBinding.bind(view)

        val user = repository.getCurrentUser()
        val portal = repository.getPortalConfig()
        val systems = repository.getDataSystems()

        binding.profileNameLabel.text = user.fullName
        binding.profileRoleLabel.text = "${user.role} | ${user.className}"
        binding.profileContactLabel.text = "${user.email} | ${user.phone}"
        binding.portalStatusLabel.text = "${getString(R.string.portal_status_subtitle)}\n\n${portal.note}"
        binding.portalEndpointLabel.text = "${portal.siteUrl} | ${portal.platformGuess}"

        binding.openPortalButton.setOnClickListener {
            findNavController().navigateSingleTop(R.id.portalFragment)
        }
        binding.openMessagesButton.setOnClickListener {
            findNavController().navigateSingleTop(R.id.messagesFragment)
        }
        binding.signOutButton.setOnClickListener {
            repository.logout()
            findNavController().navigate(
                R.id.loginFragment,
                null,
                NavOptions.Builder()
                    .setPopUpTo(R.id.nav_graph, true)
                    .build(),
            )
        }

        if (systems.isEmpty()) {
            binding.systemContainer.showEmptyState(getString(R.string.empty_state))
            return
        }

        binding.systemContainer.removeAllViews()
        systems.forEach { system ->
            val itemView = binding.systemContainer.inflate(layoutInflater, R.layout.item_system_card)
            itemView.findViewById<TextView>(R.id.systemTitle).text = system.title
            itemView.findViewById<TextView>(R.id.systemDescription).text = system.description
            itemView.findViewById<TextView>(R.id.systemEndpoint).text = system.endpoint
            itemView.findViewById<TextView>(R.id.systemStatus).apply {
                text = system.status
                when (system.status) {
                    "Kontrak siap" ->
                        applyBadgeStyle(R.color.status_success, R.color.status_success_text)

                    else ->
                        applyBadgeStyle(R.color.status_info, R.color.status_info_text)
                }
            }
            binding.systemContainer.addView(itemView)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
