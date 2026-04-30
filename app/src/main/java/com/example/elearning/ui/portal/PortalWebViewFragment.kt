package com.example.elearning.ui.portal

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.addCallback
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.elearning.MainActivity
import com.example.elearning.R
import com.example.elearning.data.PortalRepositoryProvider
import com.example.elearning.databinding.FragmentPortalBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText

class PortalWebViewFragment : Fragment(R.layout.fragment_portal) {

    private var _binding: FragmentPortalBinding? = null
    private val binding get() = _binding!!
    private val repository = PortalRepositoryProvider.repository

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentPortalBinding.bind(view)

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            repository.recordSecurityEvent(
                type = "BACK_BLOCKED",
                message = "Siswa menekan tombol kembali saat sesi ujian aktif.",
            )
            Snackbar.make(binding.root, "Gunakan kode keluar dari pengawas untuk menutup ujian.", Snackbar.LENGTH_SHORT).show()
        }

        val session = repository.getCurrentExamSession()
        if (session == null) {
            findNavController().navigate(R.id.action_global_loginFragment)
            return
        }

        (requireActivity() as? MainActivity)?.activateExamLock()

        val portalUrl = session.examUrl
        binding.portalUrlLabel.text = "${session.examTitle} | ${session.studentName} | ${session.startedAt}"

        configureWebView()
        configureButtons()

        val restored = savedInstanceState?.let { binding.portalWebView.restoreState(it) } != null
        if (!restored) {
            binding.portalWebView.loadUrl(portalUrl)
        }
    }

    private fun configureButtons() {
        binding.reloadButton.setOnClickListener {
            binding.portalWebView.reload()
        }
        binding.exitExamButton.setOnClickListener {
            showExitDialog()
        }
    }

    private fun configureWebView() {
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(binding.portalWebView, true)

        binding.portalWebView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadsImagesAutomatically = true
            useWideViewPort = true
            loadWithOverviewMode = true
            builtInZoomControls = false
            displayZoomControls = false
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        }

        binding.portalWebView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                binding.portalProgress.progress = newProgress
                binding.portalProgress.isVisible = newProgress in 1..99
            }
        }

        binding.portalWebView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?,
            ): Boolean = false

            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                super.onPageStarted(view, url, favicon)
                binding.portalStatusLabel.text = getString(R.string.portal_loading)
                if (!url.isNullOrBlank()) {
                    binding.portalUrlLabel.text = "${repository.getCurrentExamSession()?.examTitle.orEmpty()} | $url"
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                binding.portalStatusLabel.text = getString(R.string.portal_ready)
                if (!url.isNullOrBlank()) {
                    binding.portalUrlLabel.text = "${repository.getCurrentExamSession()?.examTitle.orEmpty()} | $url"
                }
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?,
            ) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame != false) {
                    binding.portalStatusLabel.text = getString(R.string.portal_error)
                }
            }
        }
    }

    private fun showExitDialog() {
        val input = TextInputEditText(requireContext()).apply {
            hint = getString(R.string.exam_exit_hint)
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            setSingleLine(true)
        }

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.exam_exit_title)
            .setMessage(R.string.exam_exit_message)
            .setView(input)
            .setNegativeButton(R.string.exam_exit_cancel, null)
            .setPositiveButton(R.string.exam_exit_confirm, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val exitCode = input.text?.toString().orEmpty().trim()
                dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).isEnabled = false
                Thread {
                    val result = repository.validateExitCode(exitCode)
                    activity?.runOnUiThread {
                        dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).isEnabled = true
                        if (result.success) {
                            (requireActivity() as? MainActivity)?.releaseExamLock()
                            dialog.dismiss()
                            findNavController().navigate(R.id.action_global_loginFragment)
                        } else {
                            Snackbar.make(binding.root, result.message, Snackbar.LENGTH_SHORT).show()
                        }
                    }
                }
                    .start()
            }
        }

        dialog.show()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        binding.portalWebView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroyView() {
        binding.portalWebView.apply {
            stopLoading()
            webChromeClient = null
            webViewClient = WebViewClient()
            loadUrl("about:blank")
            removeAllViews()
            destroy()
        }
        super.onDestroyView()
        _binding = null
    }
}
