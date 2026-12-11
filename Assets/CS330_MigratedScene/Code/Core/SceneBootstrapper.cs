/*
 * FILE: SceneBootstrapper.cs
 * ---------------------------
 * This file contains the implementation of the SceneBootstrapper class, which is responsible
 * for initializing and generating the scene at runtime. This central entry point for the 
 * program manages class instances and scene generation.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 11, 2026
 * LAST REVISED: December 10, 2026
 * 
 * RESPONSIBILITIES:
 * - Manage lifecycle events for procedural scene generation.
 * - Initialize and manage class instances for scene components.
 * - Load assets into the memory using the AssetManager.
 * - Generate the scene through the SceneBuilder class.
 */

using UnityEngine;
using UnityEngine.SceneManagement;

namespace CS330_MigratedScene.Code.Core
{
    using CS330_MigratedScene.Code.Graphics;

    /// <summary>
    /// This class implements MonoBehavior which provides lifecycle functions, easing Unity C# devlopment.
    /// </summary>
    public class SceneBootstrapper : MonoBehaviour
    {
        // Class objects for managing scene components
        private AssetManager m_assetManager;
        private SceneBuilder m_sceneBuilder;

        /// <summary>
        /// Prepares the scene by initializing class objects and configuring lighting
        /// </summary>
        private void Awake()
        {
            // Ensure that scene generation occurs within the correct scene
            if (SceneManager.GetActiveScene().name != "MainScene")
            {
                SceneManager.LoadScene("MainScene");
            }

            PrepareScene(); 
        }

        /// <summary>
        /// Start is called before the first frame update
        /// </summary>
        private void Start()
        {
            // Ensure that the proper scene is active before proceeding
            if (SceneManager.GetActiveScene().name != "MainScene")
            {
                Debug.LogError("MainScene is not active. Please ensure that the correct scene is loaded.");
                return;
            }

            // Build the scene objects
            // Pass in class objects to prevent duplication
            m_sceneBuilder.BuildScene(m_assetManager);
        }

        /// <summary>
        /// Initializes class instances/scene managers
        /// </summary>
        private void PrepareScene()
        {
            // Load assets (Materials and custom Meshes) by instantiating the AssetManager
            m_assetManager = new AssetManager();

            // Instantiate class object
            m_sceneBuilder = new SceneBuilder();
        }
    }
}