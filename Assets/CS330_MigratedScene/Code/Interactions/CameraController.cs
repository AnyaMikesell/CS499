/*
 * FILE: CameraController.cs
 * ---------------------------
 * This file contains the implementation of the CameraController class, which is responsible
 * for managing camera interactions within the scene while in play/game mode. Unity offers
 * built-in camera controls within the editor, but these are disabled in game mode.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 13, 2026
 * LAST REVISED: November 15, 2026
 * Orthographic and Perspective projection views fixed to match scene
 * 
 * RESPONSIBILITIES:
 * - Manage camera settings and movements.
 * - Manage camera panning, zooming, and orbiting.
 * - Process keyboard inputs that correspond to camera settings.
 * - Process scroll wheel inputs to zoom camera.
 * - Process mouse movements to orbit camera.
 * - Process switching between orthographic and perspective viewing modes.  
 * 
 * NOTE: Moving camera within game mode follows Unity's camera functionality within the editor.
 * The right mouse button must be clicked to move the camera. However, the projection mode can
 * be switched between orthographic (o) and perspective (p) without clicking the right mouse button.
 */


using UnityEngine;
using UnityEngine.InputSystem;

namespace CS330_MigratedScene.Code.Interactions
{
    public class CameraController : MonoBehaviour
    {
        // Camera object to hold main camera
        private Camera m_camera;

        // Seralized fields are visible in Unity editor but remain protected from other classes
        [SerializeField]
        private float m_zoomSpeed = 20.0f;

        [SerializeField]
        private float m_panSpeed = 15.0f;

        [SerializeField]
        private float m_orbitSpeed = 0.2f;

        [SerializeField]
        private Vector3 m_orbitPoint = Vector3.zero;   // Initialize point which camera orbits around to origin (0, 0, 0)

        /// <summary>
        /// Get main camera
        /// </summary>
        private void Awake()
        {
            m_camera = Camera.main;
        }

        /// <summary>
        /// Process user inputs each frame
        /// </summary>
        private void Update()
        {
            ProcessKeyboardInput();
            ProcessMouseInput();
        }

        /// <summary>
        /// Processes keyboard input to appropriately alter camera view.
        /// </summary>
        private void ProcessKeyboardInput()
        {
            // Verify that keyboard is connected
            if (Keyboard.current == null)
            {
                return;
            }

            // Allow switching between between camera views without pressing mouse button
            // Handle presses of keys that alter between the two view projection modes
            if (Keyboard.current.pKey.wasPressedThisFrame)
            {
                // Perspective projection
                SetPerspectiveView();
            }

            if (Keyboard.current.oKey.wasPressedThisFrame)
            {
                // Orthographic projection
                SetOrthographicView();
            }

            // End playable build by pressing escape key
            if (Keyboard.current.escapeKey.wasPressedThisFrame)
            {
                Application.Quit();
            }

            // Following Unity's editor movement capabilities,
            // Only enable movement when right mouse button is clicked
            if (Mouse.current == null || !Mouse.current.rightButton.isPressed)
            {
                return;
            }

            // Handle camera zooming
            if (Keyboard.current.wKey.isPressed)
            {
                // Zoom in/forward
                ZoomIn();
            }

            if (Keyboard.current.sKey.isPressed)
            {
                // Zoom out/backward
                ZoomOut();
            }

            // Handle potentially concurrent camera panning
            if (Keyboard.current.aKey.isPressed)
            {
                // Pan left
                PanCamera(Vector3.left);
            }

            if (Keyboard.current.dKey.isPressed)
            {
                // Pan right
                PanCamera(Vector3.right);
            }

            if (Keyboard.current.qKey.isPressed)
            {
                // Pan up
                PanCamera(Vector3.up);
            }

            if (Keyboard.current.eKey.isPressed)
            {
                // Pan down
                PanCamera(Vector3.down);
            }
        }

        /// <summary>
        /// Processes mouse input to enable orbiting
        /// </summary>
        private void ProcessMouseInput() 
        {
            // Verify that mouse is connected
            if (Mouse.current == null) 
            { 
                return; 
            }

            // Same movement functionality as used in Unity editor
            // Enable orbiting while right mouse button is pressed is pressed
            if (Mouse.current.rightButton.isPressed)
            {
                // Get pixels moved since last frame
                Vector2 mouseDelta = Mouse.current.delta.ReadValue();
                OrbitCamera(mouseDelta);
            }
        }

        /// <summary>
        /// Switches to Perspective view window
        /// </summary>
        private void SetPerspectiveView()
        {
            m_camera.orthographic = false;

            // World space position of camera's transform
            // Sets pre-set camera view to show entire scene in perspective projection view
            transform.position = new Vector3(0.0f, 12f, -16.5f);

            // Set camera rotation to look slightly down onto scene
            Quaternion rotation = Quaternion.Euler(14f, 0f, 0f);

            transform.localRotation = rotation;
        }

        /// <summary>
        /// Switches to Orthographic view window
        /// </summary>
        private void SetOrthographicView()
        {
            m_camera.orthographic = true;

            // Camera position; should just barely capture all objects
            transform.position = new Vector3(0.0f, 11.0f, -30.0f);

            // Set camera rotation to look directly at scene; no angle
            Quaternion rotation = Quaternion.Euler(0f, 0f, 0f);

            transform.localRotation = rotation;
        }

        /// <summary>
        /// Moves camera around a fixed point to allow user to look around via their mouse.
        /// </summary>
        /// <param name="mouseDelta"></param>
        private void OrbitCamera(Vector2 mouseDelta)
        {
            // RotateAround: rotates transform around axis, passing through m_orbitPoint by specified angle
            // Horizontal camera movement
            // Rotate camera around vertical axis by (pixels moved * m_orbitSpeed) degrees of rotation
            transform.RotateAround(m_orbitPoint, Vector3.up, mouseDelta.x * m_orbitSpeed);

            // Vertical camera movement
            // Rotate camera around horizontal axis by (pixels moved * m_orbitSpeed) degrees of rotation
            transform.RotateAround(m_orbitPoint, transform.right, -mouseDelta.y * m_orbitSpeed);
        }

        /// <summary>
        /// Pans camera in specified direction. Equivalent to moving along the x, y, and z axes.
        /// </summary>
        /// <param name="panDirection"></param>
        private void PanCamera(Vector3 panDirection)
        {
            // Translate: Moves camera along x, y, and z  axes by amount specified via passed in x, y, and z coordinates
            // Moves camera in specified direction by (m_panSpeed * 1 unit/second) relative to the camera's local axes
            transform.Translate(panDirection * m_panSpeed * Time.deltaTime, Space.Self);
        }

        /// <summary>
        /// Zooms the camera in
        /// </summary>
        private void ZoomIn()
        {
            // For orthographic mode, reduce view window size
            if (m_camera.orthographic)
            {
                // Clamp to a lower bound to prevent window view size from ever becoming too small
                // Max() selects larger of the two values so it never goes below 0.1
                m_camera.orthographicSize = Mathf.Max(0.1f, m_camera.orthographicSize - m_zoomSpeed * Time.deltaTime);
            }

            // For perspective, move forward
            else
            {
                transform.Translate(Vector3.forward * m_zoomSpeed * Time.deltaTime, Space.Self);
            }
        }

        /// <summary>
        /// Zooms the camera out
        /// </summary>
        private void ZoomOut()
        {
            // For orthographic mode, increase view window size
            if (m_camera.orthographic)
            {
                // Clamp to an upper bound to prevent window view size from ever becoming too large
                // Min() selects smaller of the two values, so it can't go above 100
                m_camera.orthographicSize = Mathf.Min(100f, m_camera.orthographicSize + m_zoomSpeed * Time.deltaTime);
            }

            // For perspective, move backward
            else
            {
                transform.Translate(Vector3.back * m_zoomSpeed * Time.deltaTime, Space.Self);
            }
        }
    }
}