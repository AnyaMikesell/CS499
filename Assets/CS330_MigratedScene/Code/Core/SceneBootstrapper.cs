/*
 * FILE: SceneBootstrapper.cs
 * ---------------------------
 * This file contains the implementation of the SceneBootstrapper class, which is responsible
 * for initializing and generating the scene at runtime. This central entry point for the 
 * program manages class instances, lighting configurations, and scene generation.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 11, 2026
 * LAST REVISED: November 15, 2026
 * 
 * RESPONSIBILITIES:
 * - Manage lifecycle events for procedural scene generation.
 * - Initialize and manage class instances for scene components.
 * - Load assets into the memory using the AssetManager.
 * - Configure main lighting for the scene.
 * - Generate the scene through the SceneBuilder class.
 * 
 * NOTE: Hardcoded light placement values should eventually be removed to improve maintainability.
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
        /// Initializes class instances/scene managers and configures lighting
        /// </summary>
        private void PrepareScene()
        {
            // Load assets (Materials and custom Meshes) by instantiating the AssetManager
            m_assetManager = new AssetManager();

            // Instantiate class object
            m_sceneBuilder = new SceneBuilder();

            // Main lights only
            ConfigureLighting();
        }

        /// <summary>
        /// Configures main lighting for the scene. 
        /// </summary>
        private void ConfigureLighting()
        {
            // Empty game object to connect lights to 
            GameObject emptyLightObject = new GameObject("EmptyLightObject");

            // Allows additional lights to actual show up
            emptyLightObject.AddComponent<UnityEngine.Rendering.Universal.UniversalAdditionalLightData>();

            /*
             * Create Directional light -- casts even base light onto all objects in scene
             */

            // Needs very low intensity or it washes out the scene
            float directionalLightIntensity = 0.04f;

            Light directionalLight = LightingManager.CreateDirectionalLight("DirectionalLight", Color.lightYellow, directionalLightIntensity, LightShadows.None);

            /* 
             * Create Point light 1 -- Right side of scene 
             */

            float pointLightOneIntensity = 35f;
            float pointLightOneRange = 20f;

            Light pointLight1 = LightingManager.CreatePointLight("RightPointLight", Color.gray3, pointLightOneIntensity, pointLightOneRange, LightShadows.None);
            pointLight1.transform.localPosition = new Vector3(9f, 6f, -3f);

            // Attach to empty object so it shows up
            pointLight1.transform.SetParent(emptyLightObject.transform, true);

            /*
             * Create Point light 2 -- Left side of scene
             */

            float pointLightTwoIntensity = 20f;
            float pointLightTwoRange = 20f;

            Light pointLight2 = LightingManager.CreatePointLight("LeftPointLight", Color.gray4, pointLightTwoIntensity, pointLightTwoRange, LightShadows.None);
            pointLight2.transform.localPosition = new Vector3(-11f, 8f, -1.5f);

            // Attach to empty object so it shows up
            pointLight2.transform.SetParent(emptyLightObject.transform, true);

        }

    }
}