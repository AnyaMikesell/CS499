/*
 * FILE: RestartSimulation.cs
 * ---------------------------
 * This file contains the implementation of the RestartSimulation class, which is responsible
 * for restarting the simulation upon user request.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: December 11, 2026
 * LAST REVISED: December 11, 2026
 * 
 * RESPONSIBILITIES:
 * - Restart simulation.
 */

using UnityEngine;
using UnityEngine.SceneManagement;

namespace CS330_MigratedScene.Code.Interactions
{
    public class RestartSimulation : MonoBehaviour
    {
        /// <summary>
        /// Restarts the simulation.
        /// </summary>
        public void RestartScene()
        {
            SceneManager.LoadScene(SceneManager.GetActiveScene().buildIndex);
        }
    }
}
