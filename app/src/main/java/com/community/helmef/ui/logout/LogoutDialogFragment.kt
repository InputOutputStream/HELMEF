package com.community.helmef.ui.logout

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.community.helmef.LoginActivity
import com.community.helmef.R
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class LogoutDialogFragment : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_logout, container, false)

        // Initialisation des boutons
        val cancelLogoutButton = view.findViewById<MaterialButton>(R.id.cancelLogoutButton)
        val logOutButton = view.findViewById<MaterialButton>(R.id.logOut)

        // Action du bouton "Non, revenir"
        cancelLogoutButton.setOnClickListener {
            dismiss()  // Ferme le BottomSheet
        }

        // Action du bouton "Oui, me déconnecter"
        logOutButton.setOnClickListener {
            logoutUser()
        }

        return view
    }

    /**
     * Fonction pour déconnecter l'utilisateur
     */
    private fun logoutUser() {
        // Déconnexion via Firebase
        FirebaseAuth.getInstance().signOut()

        // Mise à jour des SharedPreferences pour marquer l'état de déconnexion
        val sharedPreferences = requireContext().getSharedPreferences("UserPreferences", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putBoolean("isLoggedIn", false)
        editor.apply()

        // Afficher un message de confirmation
        Toast.makeText(requireContext(), "Déconnexion réussie", Toast.LENGTH_SHORT).show()

        // Rediriger l'utilisateur vers l'écran de connexion
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)

        // Terminer l'activité actuelle
        requireActivity().finish()
    }
}
