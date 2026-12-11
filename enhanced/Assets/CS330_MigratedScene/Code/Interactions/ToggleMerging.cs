/*
 * FILE: ToggleMerging.cs
 * ---------------------------
 * This file contains the implementation of the ToggleMerging class, which is responsible
 * for managing the state of the WaxSphere merging button. This allows users to toggle 
 * on/off WaxSphere merging. 
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 25, 2026
 * LAST REVISED: November 25, 2026
 * 
 * RESPONSIBILITIES:
 * - Update Toggle Merge button state.
 * - Update button label and color to reflect button state.
 */

using CS330_MigratedScene.Code.Simulations;
using TMPro;
using UnityEngine;
using UnityEngine.UI;

namespace CS330_MigratedScene.Code.Interactions
{
    public class ToggleMerging : MonoBehaviour
    {
        [SerializeField]
        private WaxSphereSimulation m_simulation;

        private TMP_Text m_buttonLabel;
        private Image m_buttonImage;
        private bool m_mergeEnabled = false;

        // On color is muted green, off color is muted red.
        private readonly Color m_colorOn = new Color(0f, 0.28f, 1.64e-08f, 0.9f);
        private readonly Color m_colorOff = new Color(0.47f, 0f, 0f, 0.9f);

        /// <summary>
        /// Initializes the merge toggle button.
        /// </summary>
        private void Awake()
        {
            // Move button so it isn't blocking scene
            // Moved so it is anchored to top-left corner
            if (TryGetComponent<RectTransform>(out RectTransform rectTransform))
            {
                rectTransform.anchorMin = new Vector2(0f, 1f);
                rectTransform.anchorMax = new Vector2(0f, 1f);
                rectTransform.pivot = new Vector2(0f, 1f);
                rectTransform.anchoredPosition = new Vector2(2f, -2f);
                rectTransform.sizeDelta = new Vector2(198f, 40f);
            }

            // Get child component and image so that button label and color can be updated
            m_buttonLabel = GetComponentInChildren<TMP_Text>();
            m_buttonImage = GetComponent<Image>();

            UpdateButtonVisuals();

            // Get button and connect it to listener component
            if (TryGetComponent<Button>(out Button mergeToggle))
            {
                mergeToggle.onClick.AddListener(OnToggleChanged);
            }
        }

        /// <summary>
        /// Associates the specified WaxSphereSimulation instance with this object.
        /// </summary>
        /// <param name="simulation">The WaxSphereSimulation instance to associate.</param>
        public void Initialize(WaxSphereSimulation simulation)
        {
            m_simulation = simulation;
        }

        /// <summary>
        /// Toggles the merging state of the simulation.
        /// </summary>
        /// <remarks>Logs a warning if the simulation reference is missing.</remarks>
        public void OnToggleChanged()
        {
            // Make sure simulation is initialized
            if (m_simulation == null)
            {
                m_simulation = FindAnyObjectByType<WaxSphereSimulation>();
            }

            // As long as simulation is initialized, listen for user input and toggle merging functionality
            if (m_simulation != null)
            {
                m_simulation.ToggleMerging();

                // Toggle the local button state and update the label and color
                m_mergeEnabled = !m_mergeEnabled;
                UpdateButtonVisuals();
            }
            else
            {
                Debug.LogWarning("WaxSphereSimulation reference is missing on ToggleMerging!");
            }
        }

        /// <summary>
        /// Updates the button label and color upon user action.
        /// </summary>
        private void UpdateButtonVisuals()
        {
            // Set button label to reflect button state
            if (m_buttonLabel != null)
            {
                if (m_mergeEnabled)
                {
                    m_buttonLabel.text = "Merging: ON";
                }
                else
                {
                    m_buttonLabel.text = "Merging: OFF";
                }
            }

            // Set button color to reflect button state
            // Red = off
            // Green = on
            if (m_buttonImage != null)
            {
                if (m_mergeEnabled)
                {
                    m_buttonImage.color = m_colorOn;
                }
                else
                {
                    m_buttonImage.color = m_colorOff;
                }
            }
        }
    }
}