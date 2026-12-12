/*
 * FILE: WaxSphereSimulation.cs
 * ---------------------------
 * This file contains the implementation of the WaxSphereSimulation class, which is responsible
 * for managing the movement of the lava lamp wax spheres and detecting and resolving collisions.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 20, 2026
 * LAST REVISED: December 11, 2026
 * 
 * RESPONSIBILITIES:
 * - Manage wax sphere movement.
 * - Detect wax sphere collisions.
 * - Resolve wax sphere collisions.
 * - Manage wax sphere merging and separations.
 */

using System.Collections.Generic;
using UnityEngine;

namespace CS330_MigratedScene.Code.Simulations
{
    using CS330_MigratedScene.Code.Core;
    using CS330_MigratedScene.Code.Core.Helpers;
    using UnityEngine.SceneManagement;

    public class WaxSphereSimulation : MonoBehaviour
    {
        // Metric system used to adhere to Unit's meter-based positioning and scaling
        private LavaLampData m_lavaLampData;
        private List<WaxSphere> m_waxSpheres;
        private float m_heatingRate;
        private float m_coolingRate;
        
        // Percentage of glass cylinder height at which sphere direction changes
        private readonly float m_heatHeightCutoff = 0.80f;
        private readonly float m_coolHeightCutoff = 0.20f;
        private readonly float m_gravity = 9.81f;               // Units: m/s^(2)
        private readonly float m_liquidDensity = 1000f;         // Units: kg/m^(3)  density of water
        private readonly float m_separationFactor = 0.15f;      // Degree of separation between spheres to enable dynamic separations

        // Enables timed delay to simulation start so it doesn't appear jumpy immediately upon pressing play
        private readonly float m_startDelay = 1f;
        private float m_elapsedTime = 0f;
        private readonly float m_mergeUnlockTime = 5f;

        // Reduce frequency of merging using timed delay
        private float m_timeSinceLastMerge = 0f;
        private readonly float m_mergeCooldownTime = 0.75f;
        private float m_elapsedMergeTime = 0f;

        // Allow users to turn on/off merging
        // Simulation is far more realistic with merging turned off
        private bool m_enableMerging = false;

        /// <summary>
        /// Starts the lava lamp simulation.
        /// </summary>
        /// <param name="lavaLampData"></param>
        public void Initialize(LavaLampData lavaLampData)
        {
            // Verify that the data object is not empty
            if (lavaLampData == null)
            {
                Debug.LogError("LavaLampData object is null.");
                return;
            }

            m_lavaLampData = lavaLampData;

            // Verify that the list of wax spheres was populated before assigning
            if (m_lavaLampData.WaxSpheresList == null)
            {
                Debug.LogError("WaxSpheresList is null.");
                return;
            }

            m_waxSpheres = m_lavaLampData.WaxSpheresList;
            // heatingRate is dependent on lamp size; larger lamps heat slower, smaller lamps heat faster
            m_heatingRate = 1f / (m_lavaLampData.GlassCylinderTop - m_lavaLampData.GlassCylinderBottom);
            // Real lava lamps take longer to cool than to heat
            m_coolingRate = m_heatingRate * 0.85f;

            InitializeTemperatures();
        }

        // Necessary property for testing performance of simulation
        // Gives access to the list of wax spheres and the lava lamp data for testing purposes
        public LavaLampData GetLampData()
        {
            return m_lavaLampData;
        }

        /// <summary>
        /// Updates simulation state at fixed time intervals.
        /// </summary>
        /// <remarks>Called at a consistent, independent rate to ensure stable physics and simulation updates.</remarks>
        private void FixedUpdate()
        {
            // Wait a second to start simulation so that scene has time to fully render before simulation begins
            if (m_elapsedTime < m_startDelay)
            {
                m_elapsedTime += Time.fixedDeltaTime;
                return;
            }

            StepSimulation();
        }

        /// <summary>
        /// Advances the simulation by updating temperatures, sphere positions, handling collisions, and synchronizing
        /// positional transforms.
        /// </summary>
        public void StepSimulation()
        {
            UpdateTemperatures();
            UpdateSpherePositions();
            HandleCollisions();
            SyncPositionalTransforms();
            m_timeSinceLastMerge += Time.fixedDeltaTime;
        }

        /// <summary>
        /// Toggles merging functionality.
        /// </summary>
        public void ToggleMerging()
        {
            m_enableMerging = !m_enableMerging;
        }


        /// <summary>
        /// Initializes the temperature of the wax spheres based on their normalized heights within the lava lamp,
        /// with spheres closer to the heat source (bottom) being granted higher temperatures.
        /// </summary>
        private void InitializeTemperatures()
        {
            for (int i = 0; i < m_waxSpheres.Count; i++)
            {
                WaxSphere sphere = m_waxSpheres[i];

                float normalizedHeight = (sphere.Position.y - m_lavaLampData.GlassCylinderBottom) / 
                    (m_lavaLampData.GlassCylinderTop - m_lavaLampData.GlassCylinderBottom);

                // Temperature is based on sphere height; clamp to 0-1 range
                sphere.Temperature = Mathf.Clamp01(1f - normalizedHeight);
                m_waxSpheres[i] = sphere;
            }
        }

        /// <summary>
        /// Updates the wax sphere temperatures based on their heights within the lava lamp.
        /// </summary>
        private void UpdateTemperatures()
        {
            for (int i = 0; i < m_waxSpheres.Count; i++)
            {
                WaxSphere sphere = m_waxSpheres[i];

                // If top of sphere is above the heating height cut off, begin to cool
                if (sphere.GetTopY() > m_lavaLampData.GetHeightFromPercentage(m_heatHeightCutoff))
                {
                    // Temperature is clamped to a range from 0 to 1 to ensure normalization of heat values
                    sphere.Temperature = Mathf.Clamp01(sphere.Temperature - (m_coolingRate * Time.fixedDeltaTime));
                }

                // If bottom of sphere is below the cooling height cut off, heat back up (since the wax would be closer to heat source)
                else if (sphere.GetBottomY() < m_lavaLampData.GetHeightFromPercentage(m_coolHeightCutoff))
                {
                    sphere.Temperature = Mathf.Clamp01(sphere.Temperature + (m_heatingRate * Time.fixedDeltaTime));
                }

                // Write data back to list
                m_waxSpheres[i] = sphere;
            }
        }

        /// <summary>
        /// Updates the positions and velocities of wax spheres based on temperature, buoyancy, gravity, and drag.
        /// Adds oscillation to spheres as well for realistic movement.
        /// </summary>
        /// <remarks>Uses a fixed timestep to ensure smooth simulation and clamps movement to prevent instability.
        /// Applies sine wave oscillation to horizontal axes and enforces boundary constraints within the
        /// lava lamp.</remarks>
        private void UpdateSpherePositions()
        {
            // Fixed timestep to allow oscillation to occur more than once per frame
            int timeSteps = 4;
            float deltaTime = Time.fixedDeltaTime / timeSteps;

            for (int i = 0; i < m_waxSpheres.Count; i++)
            {
                // Get WaxSphere object
                WaxSphere sphere = m_waxSpheres[i];

                // Interpolate to retrieve appropriate volume based on heat
                float currentVolume = Mathf.Lerp(sphere.ColdVolume, sphere.HotVolume, sphere.Temperature);
                sphere.Volume = currentVolume;

                // Use fixed timesteps to prevent jumpiness and invalid movement caused
                // by sphere velocities and FixedUpdate-only movement
                for (int j = 0; j < timeSteps; j++)
                {
                    float buoyancy = (m_liquidDensity * currentVolume * m_gravity);
                    float gravitationalForce = sphere.Mass * m_gravity;
                    float drag = 30f * sphere.DragCoefficient * sphere.Velocity.y;

                    float netForce = buoyancy - gravitationalForce - drag;
                    float acceleration = netForce / sphere.Mass;

                    // Update sphere velocity and position
                    sphere.Velocity.y += acceleration * deltaTime;

                    // Clamp vertical positional change per iteration to a max of 25% of sphere's radius
                    float maxChange = sphere.Radius * 0.25f;
                    float deltaY = Mathf.Clamp(sphere.Velocity.y * deltaTime, -maxChange, maxChange);
                    sphere.Position.y += deltaY;
                }

                // Add sine wave for X-axis and Z-axis oscillation.
                // Shift angle by adding sphere's vertical position
                // Angle changes by 1.5 radians/second
                float waveAngle = (Time.time * 1.5f) + (sphere.Position.y * 1f) + i;
                float waveSpeed = 0.02f;

                sphere.Position.x = sphere.InitialX + Mathf.Sin(waveAngle) * waveSpeed;
                sphere.Position.z = sphere.InitialZ + Mathf.Cos(waveAngle) * waveSpeed;

                // Verify that the sphere doesn't move past cylinder bounds
                sphere.Position = ClampInsideLavaLamp(
                    sphere.Position, 
                    sphere.Radius, 
                    m_lavaLampData);

                // Write modified values back to correct WaxSphere instance
                m_waxSpheres[i] = sphere;
            }
        }

        /// <summary>
        /// Performs brute-force collision detection and resolution. 
        /// </summary>
        private void HandleCollisions()
        {
            for (int i = 0; i < m_waxSpheres.Count; i++)
            {
                // Check for sphere-wall collisions
                if (CollisionHelper.CheckSphereWallCollision(m_waxSpheres[i], m_lavaLampData))
                {
                    // Adjust sphere positions to gently slide against wall to resolve collision
                    AdjustSpherePosition(i);
                }

                for (int j = i + 1; j < m_waxSpheres.Count; j++)
                {
                    // Check for sphere-sphere collisions
                    if (!CollisionHelper.CheckSphereSphereCollision(
                        m_waxSpheres[i].Position,
                        m_waxSpheres[i].Radius,
                        m_waxSpheres[j].Position,
                        m_waxSpheres[j].Radius))
                    {
                        continue;
                    }
                   
                    float overlap = CollisionHelper.CalculateSphereOverlap(
                        m_waxSpheres[i].Position, 
                        m_waxSpheres[i].Radius, 
                        m_waxSpheres[j].Position, 
                        m_waxSpheres[j].Radius);
                    
                    // Allows spheres to overlap up to 1/4 the smaller sphere's radius; improves realism
                    float minRadius = Mathf.Min(m_waxSpheres[i].Radius, m_waxSpheres[j].Radius);
                    float allowedOverlap = 0.25f * minRadius;

                    // Don't do anything if sphere-sphere overlap does NOT exceed allowed overlap
                    if (overlap <= allowedOverlap)
                    {
                        continue;
                    }

                    // For separation behavior; MergeSpheres calls SeparateSpheres if merging will cause collision
                    float excessOverlap = overlap - allowedOverlap;

                    // Prevent merging behavior at the very beginning of simulation
                    if (m_elapsedMergeTime < m_mergeUnlockTime)
                    {
                        m_elapsedMergeTime += Time.fixedDeltaTime;
                        continue;
                    }

                    if (CanSpheresMerge(m_waxSpheres[i], m_waxSpheres[j], overlap, minRadius))
                    {
                        if (MergeSpheres(i, j, excessOverlap, m_separationFactor))
                        {
                            m_timeSinceLastMerge = 0f;
                            return;
                        }
                    }

                    // If spheres are slow enough to merge but not overlapping enough to merge
                    else if (IsVelocityLow(m_waxSpheres[i], m_waxSpheres[j]))
                    {
                        continue;
                    }

                    // If velocity is too high, gently separate the spheres
                    // so they slide past eachother without popping or jumping off
                    else
                    {
                        SeparateSpheres(i, j, excessOverlap, m_separationFactor);
                    }
                }
            }
        }

        /// <summary>
        /// Merges two wax spheres into one sphere. The first sphere absorbs the second one and the second one is removed.
        /// However, if the resulting sphere would exceed the lava lamp bounds, the spheres are separated instead.
        /// </summary>
        /// <param name="sphereOneIndex">The list index of the first sphere to merge.</param>
        /// <param name="sphereTwoIndex">The list index of the second sphere to merge.</param>
        /// <param name="excessOverlap">The overlap amount to consider when separating spheres if merging is not possible.</param>
        /// <param name="separationFactor">A factor influencing the separation process when merging is not allowed.</param>
        /// <returns>true if the spheres merged; otherwise, false.</returns>
        private bool MergeSpheres(int sphereOneIndex, int sphereTwoIndex, float excessOverlap, float separationFactor = 1f)
        {
            // Get WaxSpheres from list
            WaxSphere sphereOne = m_waxSpheres[sphereOneIndex];
            WaxSphere sphereTwo = m_waxSpheres[sphereTwoIndex];

            // Calculate merged sphere data
            float combinedVolume = sphereOne.Volume + sphereTwo.Volume;
            float combinedMass = sphereOne.Mass + sphereTwo.Mass;
            //float combinedRadius = MathF.Cbrt((3f * combinedVolume)/ (4f * Mathf.PI));
            float combinedRadius = Mathf.Pow((3f * combinedVolume) / (4f * Mathf.PI), 1f / 3f);
            float averageTemperature = Mathf.Clamp01((sphereOne.Temperature + sphereTwo.Temperature) / 2f);

            Vector3 mergedPostion = ((sphereOne.Position * sphereOne.Mass) + (sphereTwo.Position * sphereTwo.Mass)) / combinedMass;
            Vector3 averageVelocity = (sphereOne.Velocity + sphereTwo.Velocity) / 2f;

            // Prevent merging if merge will exceed maximum permitted size
            // Allow merged sphere to fill up to 90% of glass
            if (combinedRadius >= m_lavaLampData.MaxMergeRadius)
            {
                SeparateSpheres(sphereOneIndex, sphereTwoIndex, excessOverlap, separationFactor);
                return false;
            }

            // Merge spheres into sphereOne by updating sphereOne's values
            sphereOne.Volume = combinedVolume;
            sphereOne.Mass = combinedMass;
            sphereOne.Radius = combinedRadius;
            sphereOne.Velocity = averageVelocity;
            sphereOne.Temperature = averageTemperature;

            float diameter = combinedRadius * 2f;

            sphereOne.Scale = new Vector3(diameter, diameter, diameter);
            sphereOne.SphereObject.transform.localScale = sphereOne.Scale;

            sphereOne.DragCoefficient = sphereOne.GetDragCoefficient();

            sphereOne.ColdVolume = combinedMass / WaxSphere.ColdWaxDensity;
            sphereOne.HotVolume = combinedMass / WaxSphere.HotWaxDensity;

            // Ensure merged sphere remains within lava lamp borders
            sphereOne.Position = ClampInsideLavaLamp(mergedPostion, combinedRadius, m_lavaLampData);

            // Must reset these so sine wave oscillation functions as expected
            sphereOne.InitialX = sphereOne.Position.x;
            sphereOne.InitialZ = sphereOne.Position.z;

            m_waxSpheres[sphereOneIndex] = sphereOne; 

            // Destroy second sphere and remove from list since it has merged with sphereOne
            Destroy(sphereTwo.SphereObject);
            m_waxSpheres.RemoveAt(sphereTwoIndex);

            return true;
        }

        /// <summary>
        /// Separates two spheres by adjusting their positions and velocities to resolve overlap and
        /// maintain movement within the lava lamp bounds.
        /// </summary>
        /// <param name="sphereOneIndex">The list index of the first sphere.</param>
        /// <param name="sphereTwoIndex">The list index of the second sphere.</param>
        /// <param name="excessOverlap">The amount of overlap between the spheres.</param>
        /// <param name="separationFactor">A multiplier controlling the degree of separation applied to the spheres.</param>
        private void SeparateSpheres(int sphereOneIndex, int sphereTwoIndex, float excessOverlap, float separationFactor)
        {
            WaxSphere sphereOne = m_waxSpheres[sphereOneIndex];
            WaxSphere sphereTwo = m_waxSpheres[sphereTwoIndex];

            Vector3 normalizedCollisionDistance = CollisionHelper.CalculateCollisionNormal(sphereOne.Position, sphereTwo.Position);

            // Lateral offset to prevent head-on collisions from stalling
            // Allows spheres to roll around each other via oscillation
            Vector3 lateralOffset = new Vector3(-normalizedCollisionDistance.z, 0f, normalizedCollisionDistance.x);

            if (lateralOffset.sqrMagnitude < 0.001f)
            {
                // If normalized collision distance is vertical, use a fallback horizontal offset
                lateralOffset = new Vector3(1f, 0f, 0f);
            }

            Vector3 moveDirection = (normalizedCollisionDistance + lateralOffset.normalized * 0.25f).normalized;

            // Push the spheres apart by only a fraction of the excess overlap amount 
            // Excess overlap is split evenly between spheres
            float moveDistance = (excessOverlap * separationFactor) / 2f;

            // Calculate offset to reposition spheres
            Vector3 positionOffset = moveDirection * moveDistance;

            // Project along normalized offset
            sphereOne.Position -= positionOffset;
            sphereTwo.Position += positionOffset;

            // Clamp each sphere inside lava lamp cylinder bounds
            sphereOne.Position = ClampInsideLavaLamp(sphereOne.Position, sphereOne.Radius, m_lavaLampData);
            sphereTwo.Position = ClampInsideLavaLamp(sphereTwo.Position, sphereTwo.Radius, m_lavaLampData);

            // Lower velocity just enough that separation appears fluid rather than jumpy
            sphereOne.Velocity *= 0.95f;
            sphereTwo.Velocity *= 0.95f;

            // Ensure updated WaxSphere is saved back to list
            m_waxSpheres[sphereOneIndex] = sphereOne;
            m_waxSpheres[sphereTwoIndex] = sphereTwo;
        }

        /// <summary>
        /// Adjusts the position and velocity of a wax sphere to resolve collisions with the top, bottom, and side walls
        /// of the lava lamp cylinder.
        /// </summary>
        /// <param name="sphereIndex">The list index of the wax sphere to adjust.</param>
        private void AdjustSpherePosition(int sphereIndex)
        {
            WaxSphere sphere = m_waxSpheres[sphereIndex];

            // Small offset incase sphere is merely touching wall 
            float offset = 0.005f;

            if (CollisionHelper.CheckTopWallCollision(sphere, m_lavaLampData))
            {
                // Move sphere down
                AdjustSphereHeight(sphereIndex, false);

                m_waxSpheres[sphereIndex] = sphere;
            }

            // Can't both be colliding with top and bottom, but could collide with a vertical and horizontal bounds simultaneously
            else if (CollisionHelper.CheckBottomWallCollision(sphere, m_lavaLampData))
            {
                // Move sphere up
                AdjustSphereHeight(sphereIndex, true);

                m_waxSpheres[sphereIndex] = sphere;
            }

            if (CollisionHelper.CheckSideWallCollision(sphere, m_lavaLampData))
            {
                // Calculate cylinder radius at sphere height to enable side wall collision checks
                float cylinderRadius = TaperedCylinderHelper.CalculateCylinderRadiusAtTargetHeight(
                    sphere.Position.y,
                    m_lavaLampData.ScaledGlassCylinderSize,
                    m_lavaLampData.GlassCylinderBottom,
                    m_lavaLampData.TaperedCylinderRatio);

                // Maximum distance allowed betweeen sphere center and cylinder wall
                float maxDistancePermitted = cylinderRadius - sphere.Radius;

                // Calculate distance between center of cylinder and sphere center
                float distanceX = sphere.Position.x - m_lavaLampData.GlassCylinderLocalPosition.x;
                float distanceZ = sphere.Position.z - m_lavaLampData.GlassCylinderLocalPosition.z;

                Vector2 distanceFromCenter = new Vector2(distanceX, distanceZ);

                // If sphere radius meets/exceeds cylinder radius, then sphere is too large and should be lowered
                if (maxDistancePermitted <= 0f)
                {
                    AdjustSphereHeight(sphereIndex, false);
                    m_waxSpheres[sphereIndex] = sphere;
                }

                // Ignore centered spheres as positional correction won't take
                if (distanceFromCenter.sqrMagnitude > 0.0001f)
                {
                    Vector2 direction = distanceFromCenter.normalized;
                    Vector2 correctedPosition = direction * (maxDistancePermitted - offset);

                    // Verify that positional correction will not result in additional collision
                    WaxSphere tempSphere = new WaxSphere();
                    tempSphere.Position.x = m_lavaLampData.GlassCylinderLocalPosition.x + correctedPosition.x;
                    tempSphere.Position.z = m_lavaLampData.GlassCylinderLocalPosition.z + correctedPosition.y;
                    tempSphere.Position.y = sphere.Position.y;
                    tempSphere.Radius = sphere.Radius;

                    if (!CollisionHelper.CheckSphereWallCollision(tempSphere, m_lavaLampData))
                    {
                        sphere.Position.x = tempSphere.Position.x;
                        sphere.Position.z = tempSphere.Position.z;
                    }

                    else
                    {
                        // Lower sphere as it is likely too large for current position
                        AdjustSphereHeight(sphereIndex, false);
                        m_waxSpheres[sphereIndex] = sphere;
                    }
                    
                    // Destroy temporary WaxSphere
                    Destroy(tempSphere.SphereObject);
                }

                // Ensure horizontal velocities are zeroed to prevent immediate re-collisionning with walls
                sphere.Velocity.x = 0f;
                sphere.Velocity.z = 0f;
            }
            // Update list to reflect updated sphere
            m_waxSpheres[sphereIndex] = sphere;
        }

        /// <summary>
        /// Adjusts the vertical position of a wax sphere within the glass cylinder to prevent overlap with the
        /// cylinder's top or bottom boundaries.
        /// </summary>
        /// <param name="sphereIndex">The list index of the wax sphere to modify.</param>
        /// <param name="moveUp">True to move the sphere up from the bottom of the lava lamp cylinder; false to move it down from the top of the cylinder.</param>
        private void AdjustSphereHeight(int sphereIndex, bool moveUp)
        {
            WaxSphere sphere = m_waxSpheres[sphereIndex];

            // Small arbitrary offset incase sphere is merely touching wall 
            float offset = 0.05f;

            // If sphere is colliding with bottom of glass, move it up
            if (moveUp)
            {
                sphere.Position.y = m_lavaLampData.GlassCylinderBottom + sphere.Radius + offset;
            }

            // If sphere is colliding with top of glass, move it down
            else
            {
                sphere.Position.y = m_lavaLampData.GlassCylinderTop - sphere.Radius - offset;
            }
            // Lower velocity to prevent sphere from immediately colliding with top/bottom walls again
            sphere.Velocity.y *= 0.5f;
            m_waxSpheres[sphereIndex] = sphere;
        }


        /// <summary>
        /// Syncs positional transform data for WaxSphere struct instances.
        /// This ensures that the visual outputs remain consistent with the stored data.
        /// </summary>
        private void SyncPositionalTransforms()
        {
            foreach (WaxSphere sphere in m_waxSpheres)
            {
                sphere.SphereObject.transform.localPosition = sphere.Position;
            }
        }

        /// <summary>
        /// Clamps a sphere's position to the inside of the lava lamp's glass cylinder based on the object's
        /// radius and the cylinder's taper.
        /// </summary>
        /// <param name="position">The position of the sphere.</param>
        /// <param name="radius">The radius of the sphere to be clamped.</param>
        /// <param name="lavaLamp">The lava lamp data containing the cylinder dimensions and taper ratio.</param>
        /// <returns>A Vector3 representing the clamped position within the lava lamp.</returns>
        private Vector3 ClampInsideLavaLamp(Vector3 position, float radius, LavaLampData lavaLamp)
        {
            float minimumY = lavaLamp.GlassCylinderBottom + radius;
            float maximumY = lavaLamp.GlassCylinderTop - radius;

            position.y = Mathf.Clamp(position.y, minimumY, maximumY);

            // Clamp horizontal positions to cylinder radius at sphere height
            float radiusAtHeight = TaperedCylinderHelper.CalculateCylinderRadiusAtTargetHeight(
                position.y,
                lavaLamp.ScaledGlassCylinderSize,
                lavaLamp.GlassCylinderBottom,
                lavaLamp.TaperedCylinderRatio);

            // Maximum radius allowed for sphere at current height
            float maxRadius = radiusAtHeight - radius;
            Vector2 positionXZ = new Vector2(position.x, position.z);

            if (maxRadius <= 0f)
            {
                position.x = 0f;
                position.z = 0f;
                return position;
            }

            if (positionXZ.magnitude > maxRadius)
            {
                positionXZ = positionXZ.normalized * maxRadius;
                position.x = positionXZ.x;
                position.z = positionXZ.y;
            }

            return position;
        }

        /// <summary>
        /// Determines whether or not spheres can merge based on several conditions
        /// </summary>
        /// <returns></returns>
        private bool CanSpheresMerge(WaxSphere sphereOne, WaxSphere sphereTwo, float overlap, float minRadius)
        {
            // Spheres must be overlapping by atleast 60% of smaller sphere's radius to merge
            float mergeThreshold = 0.6f * minRadius;

            bool isVelocityLow = IsVelocityLow(sphereOne, sphereTwo);

            return (m_enableMerging && 
                IsMergeCooldownComplete() && 
                AreSpheresHotEnough(sphereOne, sphereTwo) && 
                isVelocityLow && 
                overlap >= mergeThreshold);
        }

        /// <summary>
        /// Determines if sphere temperatures are warm enough to merge. 
        /// This ensures that only hot WaxSpheres can merge, improving the realism of the simulation.
        /// </summary>
        /// <param name="sphereOne">First WaxSphere whose temperature needs checked.</param>
        /// <param name="sphereTwo">Second WaxSphere whose temperature needs checked.</param>
        /// <returns>true if temperatures are above 0.5 (half-way since heat is clamped to 0-1); otherwise, false.</returns>
        private bool AreSpheresHotEnough(WaxSphere sphereOne, WaxSphere sphereTwo)
        {
            return sphereOne.Temperature > 0.6f && sphereTwo.Temperature > 0.6f;
        }

        /// <summary>
        /// Determines if cooldown period between sphere merging is complete.
        /// This prevents WaxSpheres from merging all at once which is jumpy and unrealistic.
        /// </summary>
        /// <returns>true if cooldown period is over; otherwise, false.</returns>
        private bool IsMergeCooldownComplete()
        {
            return m_timeSinceLastMerge >= m_mergeCooldownTime;
        }


        /// <summary>
        /// Determines if the sphere's velocities are low enough to merge. 
        /// Prevents Wax spheres from merging too quickly or all at once.
        /// </summary>
        /// <param name="sphereOne">First WaxSphere whose velocity needs checked.</param>
        /// <param name="sphereTwo">Second WaxSphere whose velocity needs checked.</param>
        /// <returns>true if velocities are low enough; otherwise, false.</returns>
        private bool IsVelocityLow(WaxSphere sphereOne, WaxSphere sphereTwo)
        {
            // Calculate relative velocity of the two spheres
            Vector3 relativeVelocity = sphereOne.Velocity - sphereTwo.Velocity;

            // Calculate velocityThreshold based on theoretical highest velocity of smaller sphere
            float maxBuoyancy = m_liquidDensity * Mathf.Min(sphereOne.HotVolume, sphereTwo.HotVolume) * m_gravity;
            float gravitationalForce = Mathf.Min(sphereOne.Mass, sphereTwo.Mass) * m_gravity;

            float highestVelocity = Mathf.Abs(maxBuoyancy - gravitationalForce) /
                (30f * Mathf.Min(sphereOne.DragCoefficient, sphereTwo.DragCoefficient));

            // Threshold is 25% of theoretical highest velocity
            float velocityThreshold = 0.25f * highestVelocity;

            // Merge only once sphere-sphere overlap reaches a little over half of the smaller sphere's radius
            // And only if the relative velocity is below the velocityThreshold
            bool isVelocityLow = relativeVelocity.sqrMagnitude < (velocityThreshold * velocityThreshold);

            return isVelocityLow;
        }
    }
}