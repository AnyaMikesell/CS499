/*
 * FILE: PaintingBuilder.cs
 * ---------------------------
 * This file contains the implementation of the PaintingBuilder class, which is responsible
 * for building the framed galaxy painting object.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 13, 2026
 * LAST REVISED: November 18, 2026
 * 
 * RESPONSIBILITIES:
 * - Constructs the painting object using primitive shapes.
 * - Applies appropriate transformations and materials to the painting object.
 */

using UnityEngine;

namespace CS330_MigratedScene.Code.Generation.Builders
{
    using CS330_MigratedScene.Code.Core.Helpers;
    using CS330_MigratedScene.Code.Graphics;
    public class PaintingBuilder
    {
        /// <summary>
        /// Constructs the framed galaxy painting object using the cube and quad primitives.
        /// </summary>
        /// <param name="assetManager"></param>
        /// <returns>Painting as a GameObject</returns>
        public GameObject BuildPainting(AssetManager assetManager)
        {
            GameObject painting = new GameObject("Painting");

            Material galaxyPaintingMaterial = assetManager.GetMaterial("M_Painting");

            Material goldFrameMaterial = assetManager.GetMaterial("M_Gold");

            float origin = 0.0f;
            float frameWidth = 9.0f;
            float frameHeight = 6.0f;
            float frameThickness = 0.2f;

            float framePositionZ = origin - (frameThickness / 2f);

            // Border space between painting and frame edge
            float border = 0.4f;

            // Offset to prevent z-fighting
            float offset = 0.005f;

            float paintingWidth = frameWidth - border;
            float paintingHeight = frameHeight - border;

            float onePointTwoScale = 1.2f;

            /*
             * Build picture frame using flattened cube
             */

            GameObject pictureFrame = MeshBuilder.BuildPrimitiveMesh(PrimitiveType.Cube, goldFrameMaterial);
            pictureFrame.name = "PictureFrame";

            Vector3 pictureFrameScale = new Vector3(frameWidth, frameHeight, frameThickness);

            Vector3 pictureFramePosition = new Vector3(origin, origin, framePositionZ);

            TransformHelper.SetTransforms(pictureFrame, pictureFramePosition, pictureFrameScale, Quaternion.identity, painting.transform);

            /* 
             * Build painting using quad 
             */

            GameObject galaxyPaintingQuad = MeshBuilder.BuildPrimitiveMesh(PrimitiveType.Quad, galaxyPaintingMaterial);
            galaxyPaintingQuad.name = "GalaxyPainting";

            Vector3 paintingScale = new Vector3(paintingWidth, paintingHeight, 1.0f);

            float paintingPositionZ = framePositionZ - (frameThickness / 2f) - offset;

            Vector3 paintingPosition = new Vector3(origin, origin, paintingPositionZ);

            TransformHelper.SetTransforms(galaxyPaintingQuad, paintingPosition, paintingScale, Quaternion.identity, painting.transform);

            // Scale as a whole to better match original scene
            painting.transform.localScale = new Vector3(onePointTwoScale, onePointTwoScale, onePointTwoScale);

            return painting;
        }
    }
}