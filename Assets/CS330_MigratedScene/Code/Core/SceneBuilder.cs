/*
 * FILE: SceneBuilder.cs
 * ---------------------------
 * This file contains the implementation of the SceneBuilder class, which is responsible
 * for building the scene and its objects. This class manages the scene objects.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 11, 2026
 * LAST REVISED: November 18, 2026
 * 
 * RESPONSIBILITIES:
 * - Construct scene objects by calling individual object builders.
 * - Place scene objects in appropriate positions.
 */

using UnityEngine;

namespace CS330_MigratedScene.Code.Core
{
    using CS330_MigratedScene.Code.Generation.Builders;
    using CS330_MigratedScene.Code.Graphics;
    using CS330_MigratedScene.Code.Core.Helpers;

    public class SceneBuilder
    {
        // Class objects
        private readonly TableBuilder m_tableBuilder;
        private readonly WallBuilder m_wallBuilder;
        private readonly LavaLampBuilder m_lavaLampBuilder;
        private readonly SwordStandBuilder m_swordStandBuilder;
        private readonly SwordBuilder m_swordBuilder;
        private readonly CandleBuilder m_candleBuilder;
        private readonly MusicBoxBuilder m_musicBoxBuilder;
        private readonly TreeBuilder m_treeBuilder;
        private readonly GoldenSnitchBuilder m_goldenSnitchBuilder;
        private readonly PaintingBuilder m_paintingBuilder;
        private readonly LightSwitchBuilder m_lightSwitchBuilder;

        // This allows for procedural placement of items in scene based on table scale
        private static readonly float m_tableWidth = 20.0f;
        private static readonly float m_tableHeight = 0.5f;
        private static readonly float m_tableLength = 15.0f;

        private static readonly float m_origin = 0.0f;
        private static readonly float m_border = 2f;

        private static readonly float m_rotatedObjectInset = 1.5f;

        /// <summary>
        /// Instantiates object builder class instances.
        /// </summary>
        public SceneBuilder()
        {
            m_tableBuilder = new TableBuilder();
            m_wallBuilder = new WallBuilder();
            m_lavaLampBuilder = new LavaLampBuilder();
            m_swordStandBuilder = new SwordStandBuilder();
            m_swordBuilder = new SwordBuilder();
            m_candleBuilder = new CandleBuilder();
            m_musicBoxBuilder = new MusicBoxBuilder();
            m_treeBuilder = new TreeBuilder();
            m_goldenSnitchBuilder = new GoldenSnitchBuilder();
            m_paintingBuilder = new PaintingBuilder();
            m_lightSwitchBuilder = new LightSwitchBuilder();
        }

        /// <summary>
        /// Constructs the scene by calling the appropriate helper methods.
        /// </summary>
        /// <param name="assetManager">AssetManager class instance. Needed to access materials and meshes.</param>
        public void BuildScene(AssetManager assetManager)
        {
            // Must use empty GameObjects to group objects within scene
            // They're essentially containers; negligible impact on memory and performance.
            // This prevents object scaling issues.

            // Root scene object
            GameObject rootObject = CreateContainer("SceneRoot", Vector3.one, null);

            // Create empty object to group table and items that sit on it
            GameObject tableGroup = CreateContainer("TableGroup", Vector3.one, rootObject.transform);

            // Create empty object to group wall and items on wall
            GameObject wallGroup = CreateContainer("WallGroup", Vector3.one, rootObject.transform);

            BuildTableGroup(tableGroup.transform, assetManager);

            BuildWallGroup(wallGroup.transform, assetManager);
        }

        /// <summary>
        /// Creates a container with the specified name, scale, and parent transform.
        /// </summary>
        /// <param name="name">The name to assign to the new GameObject.</param>
        /// <param name="scale">The local scale to apply to the GameObject.</param>
        /// <param name="parentObject">The parent Transform object to which the GameObject will be attached.</param>
        /// <returns>New container as a GameObject.</returns>
        private GameObject CreateContainer(string name, Vector3 scale, Transform parentObject)
        {
            GameObject container = new GameObject(name);

            // Call helper function to set transforms
            TransformHelper.SetTransforms(container, Vector3.zero, scale, Quaternion.identity, parentObject);

            return container;
        }

        /// <summary>
        /// Builds the group of objects on the table by calling the individual object builders.
        /// </summary>
        /// <param name="tableGroup">Parent container for group of objects.</param>
        /// <param name="assetManager">Needed to access materials and meshes.</param>
        private void BuildTableGroup(Transform tableGroup, AssetManager assetManager)
        {
            /*********************************************************
            * Build table 
            *********************************************************/
            GameObject table = m_tableBuilder.BuildTable(assetManager);

            // Set table scale; arbitrary value used to determine scale and 
            // placement of objects on table to match original real-world scene
            Vector3 tableScale = new Vector3(m_tableWidth, m_tableHeight, m_tableLength);

            // Set position as the origin, set the scale (no rotation needed), and set as child of tableGroup
            TransformHelper.SetTransforms(table, Vector3.zero, tableScale, Quaternion.identity, tableGroup.transform);

            /*********************************************************
             * Build lavaLamp object
             *********************************************************/
            GameObject lavaLamp = m_lavaLampBuilder.BuildLavaLamp(assetManager);

            // Positioned at the back left corner of the table
            float lavaLampPositionX = GetLeftTableEdgePosition(lavaLamp.transform.localScale.x / 2);
            float lavaLampPositionY = GetTableTopHeight();
            float lavaLampPositionZ = GetBackTableEdgePosition(lavaLamp.transform.localScale.z / 2);

            Vector3 lavaLampPosition = new Vector3(lavaLampPositionX, lavaLampPositionY, lavaLampPositionZ);

            TransformHelper.SetTransforms(lavaLamp, lavaLampPosition, Vector3.one, Quaternion.identity, tableGroup.transform);

            /*********************************************************
             * Build  swordStand object
             *********************************************************/
            GameObject swordStand = m_swordStandBuilder.BuildSwordStand(assetManager);

            // Positioned at front left corner of the table
            float swordStandLeftTableEdgeInset = (swordStand.transform.localScale.x / 2) + m_rotatedObjectInset;
            float swordStandFrontTableEdgeInset = (swordStand.transform.localScale.z / 2) + swordStand.transform.localScale.z + m_rotatedObjectInset;

            // Positioned to be visually on top of table
            float swordStandPositionX = GetLeftTableEdgePosition(swordStandLeftTableEdgeInset);
            float swordStandPositionY = GetTableTopHeight();
            float swordStandPositionZ = GetFrontTableEdgePosition(swordStandFrontTableEdgeInset);

            Vector3 swordStandPosition = new Vector3(swordStandPositionX, swordStandPositionY, swordStandPositionZ);

            // Tilt horizontally (pivot around Y-axis) by 20 degrees to match original scene
            Quaternion swordStandRotation = Quaternion.Euler(m_origin, 20.0f, m_origin);

            TransformHelper.SetTransforms(swordStand, swordStandPosition, Vector3.one, swordStandRotation, tableGroup.transform);

            /*********************************************************
             * Build sword object
             *********************************************************/
            GameObject sword = m_swordBuilder.BuildSword(assetManager);

            // Sword needs to rest 1.2 units above and 2 units in front of swordStand pivot point
            float swordOffsetY = 1.2f;
            float swordOffsetZ = 2f;

            // Positioned so guard arms of sword sit on swordStand's arms
            float swordPositionY = m_origin + swordOffsetY;
            float swordPositionZ = m_origin - swordOffsetZ;

            Vector3 swordPosition = new Vector3(m_origin, swordPositionY, swordPositionZ);

            // Blade is angled up towards back wall
            Quaternion swordRotation = Quaternion.Euler(-50f, m_origin, m_origin);

            TransformHelper.SetTransforms(sword, swordPosition, Vector3.one, swordRotation, swordStand.transform);

            /*********************************************************
             * Build candle object
             *********************************************************/
            GameObject candle = m_candleBuilder.BuildCandle(assetManager);

            // Centered ontop of the table
            float candlePositionY = GetTableTopHeight();

            Vector3 candlePosition = new Vector3(m_origin, candlePositionY, m_origin);

            TransformHelper.SetTransforms(candle, candlePosition, Vector3.one, Quaternion.identity, tableGroup.transform);

            /*********************************************************
             * Build muisc box object
             *********************************************************/
            GameObject musicBox = m_musicBoxBuilder.BuildMusicBox(assetManager);

            // Positioned at the far right corner of the table
            float musicBoxPositionX = GetRightTableEdgePosition(m_rotatedObjectInset);
            float musicBoxPositionY = GetTableTopHeight();
            float musicBoxPositionZ = GetBackTableEdgePosition(m_rotatedObjectInset);

            Vector3 musicBoxPosition = new Vector3(musicBoxPositionX, musicBoxPositionY, musicBoxPositionZ);

            // Rotated about Y-axis to turn box to the side by 15 degrees
            Quaternion musicBoxRotation = Quaternion.Euler(m_origin, 15.0f, m_origin);

            TransformHelper.SetTransforms(musicBox, musicBoxPosition, Vector3.one, musicBoxRotation, tableGroup.transform);

            /*********************************************************
             * Build tree object
             *********************************************************/
            GameObject tree = m_treeBuilder.BuildTree(assetManager);

            // Sits on top of music box and is a child of the music box
            float treePositionY = GetTableTopHeight() + musicBox.transform.localPosition.y + (musicBox.transform.localScale.y / 2) + tree.transform.localScale.y;

            Vector3 treePosition = new Vector3(m_origin, treePositionY, m_origin);

            TransformHelper.SetTransforms(tree, treePosition, Vector3.one, Quaternion.identity, musicBox.transform);

            /*********************************************************
             * Build GoldenSnitch object
             *********************************************************/
            GameObject goldenSnitch = m_goldenSnitchBuilder.BuildGoldenSnitch(assetManager);

            // Positioned at the front right corner of the table
            float goldenSnitchPositionX = GetRightTableEdgePosition(goldenSnitch.transform.localScale.x / 2);
            float goldenSnitchPositionY = GetTableTopHeight();
            float goldenSnitchPositionZ = GetFrontTableEdgePosition(goldenSnitch.transform.localScale.z / 2);

            Vector3 goldenSnitchPosition = new Vector3(goldenSnitchPositionX, goldenSnitchPositionY, goldenSnitchPositionZ);

            TransformHelper.SetTransforms(goldenSnitch, goldenSnitchPosition, Vector3.one, Quaternion.identity, tableGroup.transform);
        }

        /// <summary>
        /// Builds the group of objects on the wall by the calling the individual builder methods.
        /// </summary>
        /// <param name="wallGroup">Parent container for group of objects on wall.</param>
        /// <param name="assetManager">Needed to access materials and meshes.</param>
        private void BuildWallGroup(Transform wallGroup, AssetManager assetManager)
        {
            /*********************************************************
             * Build wall
             *********************************************************/
            GameObject wall = m_wallBuilder.BuildWall(assetManager);
            wall.name = "Wall";

            // Define wall's initial position and scale. Positioned slightly below and at back of table
            // Scaled to be 1/5 wider than table
            float wallSizeOffset = m_tableWidth / 5;
            float wallScaleX = m_tableWidth + wallSizeOffset;
            float wallScaleY = wallScaleX;
            float wallScaleZ = 1f;  // Quads don't have depth

            float wallPositionX = m_origin;
            float wallPositionY = (wallScaleY / 2) - m_border;
            float wallPositionZ = GetRawTableBackEdge();

            Vector3 wallPosition = new Vector3(wallPositionX, wallPositionY, wallPositionZ);
            Vector3 wallScale = new Vector3(wallScaleX, wallScaleY, wallScaleZ);

            TransformHelper.SetTransforms(wall, wallPosition, wallScale, Quaternion.identity, wallGroup);

            /*********************************************************
             * Build painting
             *********************************************************/
            GameObject painting = m_paintingBuilder.BuildPainting(assetManager);
            painting.name = "Painting";

            // Cenetered on the X-axis, but positioned 1/4 above the center point of the wall
            float paintingPositionY = wall.transform.localPosition.y + (wall.transform.localScale.y / 4);
            float paintingPositionZ = wall.transform.localPosition.z;

            Vector3 paintingPosition = new Vector3(m_origin, paintingPositionY, paintingPositionZ);

            TransformHelper.SetTransforms(painting, paintingPosition, Vector3.one, Quaternion.identity, wallGroup);

            /*********************************************************
             * Build lightSwitch
             *********************************************************/
            GameObject lightSwitch = m_lightSwitchBuilder.BuildLightSwitch(assetManager);

            // Positioned on lower right side of wall to the left of the music box and tree
            float lightSwitchPositionX = wall.transform.localPosition.x + (wall.transform.localScale.x / 4);
            float lightSwitchPositionY = m_origin + (wall.transform.localPosition.y / 2);
            float lightSwitchPositionZ = wall.transform.localPosition.z;

            Vector3 lightSwitchPosition = new Vector3(lightSwitchPositionX, lightSwitchPositionY, lightSwitchPositionZ);

            TransformHelper.SetTransforms(lightSwitch, lightSwitchPosition, Vector3.one, Quaternion.identity, wallGroup);

        }

        /// <summary>
        /// Calculates the localPosition for the top of the table where object bottoms should touch.
        /// </summary>
        /// <returns>Float value representing the top localPosition of the table.</returns>
        private float GetTableTopHeight()
        {
            return (m_tableHeight / 2f);
        }

        /// <summary>
        /// Calculates the raw localPosition for the table's back edge.
        /// </summary>
        /// <returns>Float value representing the raw localPosition of the table's back edge.</returns>
        private float GetRawTableBackEdge()
        {
            return (m_origin + (m_tableLength / 2));
        }

        /// <summary>
        /// Calculates a viable position at the left edge of the table, leaving a pre-set border and optional 
        /// inset between the object and the table edge.
        /// </summary>
        /// <param name="edgeInset"></param>
        /// <returns>Float value representing the minimum object edge position at the left side of the table.</returns>
        private float GetLeftTableEdgePosition(float edgeInset = 0f)
        {
            return (m_origin - (m_tableWidth / 2) + m_border + edgeInset);
        }

        /// <summary>
        /// Calculates a viable position at the right edge of the table, leaving a pre-set border and optional 
        /// inset between the object and the table edge.
        /// </summary>
        /// <param name="edgeInset"></param>
        /// <returns>Float value representing the maximum object edge position at the right side of the table.</returns>
        private float GetRightTableEdgePosition(float edgeInset = 0f)
        {
            return (m_origin + (m_tableWidth / 2) - m_border - edgeInset);
        }

        /// <summary>
        /// Calculates a viable position at the back edge of the table, leaving a pre-set border and optional 
        /// inset between the object and the table edge.
        /// </summary>
        /// <param name="edgeInset"></param>
        /// <returns>Float value representing the minimum object edge position at the back of the table.</returns>
        private float GetBackTableEdgePosition(float edgeInset = 0f)
        {
            return (GetRawTableBackEdge() - m_border - edgeInset);
        }

        /// <summary>
        /// Calculates a viable position at the front edge of the table, leaving a pre-set border and optional 
        /// inset between the object and the table edge.
        /// </summary>
        /// <param name="edgeInset"></param>
        /// <returns>Float value representing the maximum object edge position at the front of the table.</returns>
        private float GetFrontTableEdgePosition(float edgeInset = 0f)
        {
            return (m_origin - (m_tableLength / 2) + m_border + edgeInset);
        }
    }
}
