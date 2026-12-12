///////////////////////////////////////////////////////////////////////////////
// scenemanager.cpp
// ================
// This file contains the implementation of the `SceneManager` class, which is 
// responsible for managing the preparation and rendering of 3D scenes. It 
// handles textures, materials, lighting configurations, and object rendering.
//
// AUTHOR: Brian Battersby AND Anya Mikesell (Student Portion)
// INSTITUTION: Southern New Hampshire University (SNHU)
// COURSE: CS-330 Computational Graphics and Visualization
//
// INITIAL VERSION: November 1, 2023
// LAST REVISED: December 1, 2024
//
// RESPONSIBILITIES:
// - Load, bind, and manage textures in OpenGL.
// - Define materials and lighting properties for 3D objects.
// - Manage transformations and shader configurations.
// - Render complex 3D scenes using basic meshes.
//
// NOTE: This implementation leverages external libraries like `stb_image` for 
// texture loading and GLM for matrix and vector operations.
///////////////////////////////////////////////////////////////////////////////

#include "SceneManager.h"

#ifndef STB_IMAGE_IMPLEMENTATION
#define STB_IMAGE_IMPLEMENTATION
#include "stb_image.h"
#endif

#define GLM_ENABLE_EXPERIMENTAL
#include <glm/gtx/transform.hpp>

// declaration of global variables
namespace
{
	const char* g_ModelName = "model";
	const char* g_ColorValueName = "objectColor";
	const char* g_TextureValueName = "objectTexture";
	const char* g_UseTextureName = "bUseTexture";
	const char* g_UseLightingName = "bUseLighting";
}

/***********************************************************
 *  SceneManager()
 *
 *  The constructor for the class
 ***********************************************************/
SceneManager::SceneManager(ShaderManager *pShaderManager)
{
	m_pShaderManager = pShaderManager;
	m_basicMeshes = new ShapeMeshes();
}

/***********************************************************
 *  ~SceneManager()
 *
 *  The destructor for the class
 ***********************************************************/
SceneManager::~SceneManager()
{
	m_pShaderManager = NULL;
	delete m_basicMeshes;
	m_basicMeshes = NULL;
}

/***********************************************************
 *  CreateGLTexture()
 *
 *  This method is used for loading textures from image files,
 *  configuring the texture mapping parameters in OpenGL,
 *  generating the mipmaps, and loading the read texture into
 *  the next available texture slot in memory.
 ***********************************************************/
bool SceneManager::CreateGLTexture(const char* filename, std::string tag)
{
	int width = 0;
	int height = 0;
	int colorChannels = 0;
	GLuint textureID = 0;

	// indicate to always flip images vertically when loaded
	stbi_set_flip_vertically_on_load(true);

	// try to parse the image data from the specified image file
	unsigned char* image = stbi_load(
		filename,
		&width,
		&height,
		&colorChannels,
		0);

	// if the image was successfully read from the image file
	if (image)
	{
		std::cout << "Successfully loaded image:" << filename << ", width:" << width << ", height:" << height << ", channels:" << colorChannels << std::endl;

		glGenTextures(1, &textureID);
		glBindTexture(GL_TEXTURE_2D, textureID);

		// set the texture wrapping parameters
		glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_REPEAT);
		glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_REPEAT);
		// set texture filtering parameters
		glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
		glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);

		// if the loaded image is in RGB format
		if (colorChannels == 3)
			glTexImage2D(GL_TEXTURE_2D, 0, GL_RGB8, width, height, 0, GL_RGB, GL_UNSIGNED_BYTE, image);
		// if the loaded image is in RGBA format - it supports transparency
		else if (colorChannels == 4)
			glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, width, height, 0, GL_RGBA, GL_UNSIGNED_BYTE, image);
		else
		{
			std::cout << "Not implemented to handle image with " << colorChannels << " channels" << std::endl;
			return false;
		}

		// generate the texture mipmaps for mapping textures to lower resolutions
		glGenerateMipmap(GL_TEXTURE_2D);

		// free the image data from local memory
		stbi_image_free(image);
		glBindTexture(GL_TEXTURE_2D, 0); // Unbind the texture

		// register the loaded texture and associate it with the special tag string
		m_textureIDs[m_loadedTextures].ID = textureID;
		m_textureIDs[m_loadedTextures].tag = tag;
		m_loadedTextures++;

		return true;
	}

	std::cout << "Could not load image:" << filename << std::endl;

	// Error loading the image
	return false;
}

/***********************************************************
 *  BindGLTextures()
 *
 *  This method is used for binding the loaded textures to
 *  OpenGL texture memory slots.  There are up to 16 slots.
 ***********************************************************/
void SceneManager::BindGLTextures()
{
	for (int i = 0; i < m_loadedTextures; i++)
	{
		// bind textures on corresponding texture units
		glActiveTexture(GL_TEXTURE0 + i);
		glBindTexture(GL_TEXTURE_2D, m_textureIDs[i].ID);
	}
}

/***********************************************************
 *  DestroyGLTextures()
 *
 *  This method is used for freeing the memory in all the
 *  used texture memory slots.
 ***********************************************************/
void SceneManager::DestroyGLTextures()
{
	for (int i = 0; i < m_loadedTextures; i++)
	{
		glGenTextures(1, &m_textureIDs[i].ID);
	}
}

/***********************************************************
 *  FindTextureID()
 *
 *  This method is used for getting an ID for the previously
 *  loaded texture bitmap associated with the passed in tag.
 ***********************************************************/
int SceneManager::FindTextureID(std::string tag)
{
	int textureID = -1;
	int index = 0;
	bool bFound = false;

	while ((index < m_loadedTextures) && (bFound == false))
	{
		if (m_textureIDs[index].tag.compare(tag) == 0)
		{
			textureID = m_textureIDs[index].ID;
			bFound = true;
		}
		else
			index++;
	}

	return(textureID);
}

/***********************************************************
 *  FindTextureSlot()
 *
 *  This method is used for getting a slot index for the previously
 *  loaded texture bitmap associated with the passed in tag.
 ***********************************************************/
int SceneManager::FindTextureSlot(std::string tag)
{
	int textureSlot = -1;
	int index = 0;
	bool bFound = false;

	while ((index < m_loadedTextures) && (bFound == false))
	{
		if (m_textureIDs[index].tag.compare(tag) == 0)
		{
			textureSlot = index;
			bFound = true;
		}
		else
			index++;
	}

	return(textureSlot);
}

/***********************************************************
 *  FindMaterial()
 *
 *  This method is used for getting a material from the previously
 *  defined materials list that is associated with the passed in tag.
 ***********************************************************/
bool SceneManager::FindMaterial(std::string tag, OBJECT_MATERIAL& material)
{
	if (m_objectMaterials.size() == 0)
	{
		return(false);
	}

	int index = 0;
	bool bFound = false;
	while ((index < m_objectMaterials.size()) && (bFound == false))
	{
		if (m_objectMaterials[index].tag.compare(tag) == 0)
		{
			bFound = true;
			material.diffuseColor = m_objectMaterials[index].diffuseColor;
			material.specularColor = m_objectMaterials[index].specularColor;
			material.shininess = m_objectMaterials[index].shininess;
		}
		else
		{
			index++;
		}
	}

	return(true);
}

/***********************************************************
 *  SetTransformations()
 *
 *  This method is used for setting the transform buffer
 *  using the passed in transformation values.
 ***********************************************************/
void SceneManager::SetTransformations(
	glm::vec3 scaleXYZ,
	float XrotationDegrees,
	float YrotationDegrees,
	float ZrotationDegrees,
	glm::vec3 positionXYZ)
{
	// variables for this method
	glm::mat4 modelView;
	glm::mat4 scale;
	glm::mat4 rotationX;
	glm::mat4 rotationY;
	glm::mat4 rotationZ;
	glm::mat4 translation;

	// set the scale value in the transform buffer
	scale = glm::scale(scaleXYZ);
	// set the rotation values in the transform buffer
	rotationX = glm::rotate(glm::radians(XrotationDegrees), glm::vec3(1.0f, 0.0f, 0.0f));
	rotationY = glm::rotate(glm::radians(YrotationDegrees), glm::vec3(0.0f, 1.0f, 0.0f));
	rotationZ = glm::rotate(glm::radians(ZrotationDegrees), glm::vec3(0.0f, 0.0f, 1.0f));
	// set the translation value in the transform buffer
	translation = glm::translate(positionXYZ);

	modelView = translation * rotationZ * rotationY * rotationX * scale;

	if (NULL != m_pShaderManager)
	{
		m_pShaderManager->setMat4Value(g_ModelName, modelView);
	}
}

/***********************************************************
 *  SetShaderColor()
 *
 *  This method is used for setting the passed in color
 *  into the shader for the next draw command
 ***********************************************************/
void SceneManager::SetShaderColor(
	float redColorValue,
	float greenColorValue,
	float blueColorValue,
	float alphaValue)
{
	// variables for this method
	glm::vec4 currentColor;

	currentColor.r = redColorValue;
	currentColor.g = greenColorValue;
	currentColor.b = blueColorValue;
	currentColor.a = alphaValue;

	if (NULL != m_pShaderManager)
	{
		m_pShaderManager->setIntValue(g_UseTextureName, false);
		m_pShaderManager->setVec4Value(g_ColorValueName, currentColor);
	}
}

/***********************************************************
 *  SetShaderTexture()
 *
 *  This method is used for setting the texture data
 *  associated with the passed in ID into the shader.
 ***********************************************************/
void SceneManager::SetShaderTexture(
	std::string textureTag)
{
	if (NULL != m_pShaderManager)
	{
		m_pShaderManager->setIntValue(g_UseTextureName, true);

		int textureID = -1;
		textureID = FindTextureSlot(textureTag);
		m_pShaderManager->setSampler2DValue(g_TextureValueName, textureID);
	}
}

/***********************************************************
 *  SetTextureUVScale()
 *
 *  This method is used for setting the texture UV scale
 *  values into the shader.
 ***********************************************************/
void SceneManager::SetTextureUVScale(float u, float v)
{
	if (NULL != m_pShaderManager)
	{
		m_pShaderManager->setVec2Value("UVscale", glm::vec2(u, v));
	}
}

/***********************************************************
 *  SetShaderMaterial()
 *
 *  This method is used for passing the material values
 *  into the shader.
 ***********************************************************/
void SceneManager::SetShaderMaterial(
	std::string materialTag)
{
	if (m_objectMaterials.size() > 0)
	{
		OBJECT_MATERIAL material;
		bool bReturn = false;

		bReturn = FindMaterial(materialTag, material);
		if (bReturn == true)
		{
			m_pShaderManager->setVec3Value("material.diffuseColor", material.diffuseColor);
			m_pShaderManager->setVec3Value("material.specularColor", material.specularColor);
			m_pShaderManager->setFloatValue("material.shininess", material.shininess);
		}
	}
}

/**************************************************************/
/*** STUDENTS CAN MODIFY the code in the methods BELOW for  ***/
/*** preparing and rendering their own 3D replicated scenes.***/
/*** Please refer to the code in the OpenGL sample project  ***/
/*** for assistance.                                        ***/
/**************************************************************/

/***********************************************************
 *  LoadSceneTextures()
 *
 *  This method is used for preparing the 3D scene by loading
 *  the textures in memory to support the 3D scene
 *  rendering
 ***********************************************************/
void SceneManager::LoadSceneTextures()
{
	bool bReturn = false;

	// Load texture for the wall
	bReturn = CreateGLTexture("textures/stuccoWallPaint.jpg", "wall"); 

	// Load texture for the table
	bReturn = CreateGLTexture("textures/woodTable001.jpg", "table");   

	// Load texture for the candle lid and sword stand
	bReturn = CreateGLTexture("textures/pineWood.png", "pine");   

	// Load texture for the candle lid tag
	bReturn = CreateGLTexture("textures/darkLeather.png", "leather");  

	// Load texture for the box under the tree
	// I created this texture myself using inkscape
	// This is a light wood texture with enhanced sharpness and a black overlay to look painted
	bReturn = CreateGLTexture("textures/blackWood.png", "box");  

	// Load texture for the front and back box decals
	// I created this decal myself using inkscape
	// This is a bitmap tracing of Harry P font "Always" with a light wood overlay
	bReturn = CreateGLTexture("textures/HPAlways.png", "boxFront"); 

	// Load texture for the side box decals
	// I created this decal myself using inkscape
	// This is a bitmap tracing of a creative commons HP inspired image with a light wood overlay
	bReturn = CreateGLTexture("textures/HPCrest.png", "boxSide"); 

	// Load texture for the tree
	bReturn = CreateGLTexture("textures/ice.png", "tree");

	// Load texture for the lava lamp
	bReturn = CreateGLTexture("textures/blueNebula08.png", "galaxy1"); 

	// Load texture for the golden snitch
	bReturn = CreateGLTexture("textures/shinyGold.png", "gold");   

	// Load texture for the painting - I created this myself by editing and layering a few different
	// creative commons licensed images in Inkscape
	bReturn = CreateGLTexture("textures/galaxyPainting.png", "painting"); 

	// Load texture for the sword handle
	bReturn = CreateGLTexture("textures/swordHandle.png", "sword");

	// Load texture for the candy cane decoration
	bReturn = CreateGLTexture("textures/tinsel.png", "tinsel");

	// Load texture for the candy cane bow
	bReturn = CreateGLTexture("textures/sparkleRed.png", "bow"); 

	// after the texture image data is loaded into memory, the
	// loaded textures need to be bound to texture slots - there
	// are a total of 16 available slots for scene textures
	BindGLTextures();
}

/***********************************************************
 *  DefineObjectMaterials()
 *
 *  This method is used for configuring the various material
 *  settings for all of the objects within the 3D scene.
 ***********************************************************/
void SceneManager::DefineObjectMaterials()
{
	/*** Define object materials below. ***/

	// Wood material for the table
	OBJECT_MATERIAL tableMaterial;
	tableMaterial.diffuseColor = glm::vec3(0.553f, 0.314f, 0.161f);  // Rustic brown - similar to texture color
	tableMaterial.specularColor = glm::vec3(0.816f, 0.694f, 0.475f); // Slightly glossy finish
	tableMaterial.shininess = 20.0f;                                 // Moderate level of shininess
	tableMaterial.tag = "table";
	m_objectMaterials.push_back(tableMaterial);                      // Add tableMaterial to the vector of object materials

	// Paint material for the wall 
	OBJECT_MATERIAL wallMaterial;
	wallMaterial.diffuseColor = glm::vec3(0.94f, 0.92f, 0.84f);      // Eggshell white
	wallMaterial.specularColor = glm::vec3(0.05f, 0.05f, 0.05f);     // Soft and subtle dark highlights for the matte wall
	wallMaterial.shininess = 8.0f;                                   // Low level of shine
	wallMaterial.tag = "wall";
	m_objectMaterials.push_back(wallMaterial);                       // Add wallMaterial to the vector of object materials
	
	// Ceramic material for the candle body and for the black base of the Golden Snitch Dome 
	OBJECT_MATERIAL ceramicMaterial;
	ceramicMaterial.diffuseColor = glm::vec3(0.04f, 0.04f, 0.04f);   // Candle is a matte black with a very low level of sheen
	ceramicMaterial.specularColor = glm::vec3(0.08f, 0.08f, 0.08f);  // Very subtle dark highlights for the matte candle
	ceramicMaterial.shininess = 7.5f;                                // Very little sheen
	ceramicMaterial.tag = "ceramic";
	m_objectMaterials.push_back(ceramicMaterial);                    // Add ceramicMaterial to the vector of object materials

	// Wood material for the candle lid and sword stand
	OBJECT_MATERIAL woodMaterial;
	woodMaterial.diffuseColor = glm::vec3(0.83f, 0.74f, 0.58f);      // light brown pine wood color
	woodMaterial.specularColor = glm::vec3(0.9f, 0.8f, 0.6f);        // Subtle light highlights
	woodMaterial.shininess = 2.0f;                                   // Very little sheen
	woodMaterial.tag = "wood";
	m_objectMaterials.push_back(woodMaterial);                       // Add woodMaterial to the vector of object materials

	// Leather material for the candle tag
	OBJECT_MATERIAL leatherMaterial;
	leatherMaterial.diffuseColor = glm::vec3(0.33f, 0.18f, 0.13f);   // Dark brown
	leatherMaterial.specularColor = glm::vec3(0.07f, 0.05f, 0.04f);	 // Very subtle brownish highlights
	leatherMaterial.shininess = 2.0f;                                // Very little sheen
	leatherMaterial.tag = "leather";
	m_objectMaterials.push_back(leatherMaterial);                    // Add leatherMaterial to the vector of object materials
	
	// Metal material for the Lava Lamp body pieces
	OBJECT_MATERIAL metalMaterial;
	metalMaterial.diffuseColor = glm::vec3(0.02f, 0.22f, 0.47f);     // Dark blue
	metalMaterial.specularColor = glm::vec3(0.05f, 0.45f, 0.9f);     // Light blue for colored reflections/highlights
	metalMaterial.shininess = 65.0f;                                 // Fair level of shininess for the smooth metal
	metalMaterial.tag = "lavaLamp";
	m_objectMaterials.push_back(metalMaterial);                      // Add metalMaterial to the vector of object materials

	// Glass material for the lamp portion of the Lava Lamp
	OBJECT_MATERIAL glassMaterial;
	glassMaterial.diffuseColor = glm::vec3(0.80f, 0.078f, 0.95f);    // Purple-pink
	glassMaterial.specularColor = glm::vec3(0.9f, 0.9f, 0.9f);       // White highlights
	glassMaterial.shininess = 92.0f;                                 // High level of shine - Glass is very reflective
	glassMaterial.tag = "glass";
	m_objectMaterials.push_back(glassMaterial);                      // Add glassMaterial to the vector of object materials

	// Dark wood material for the box under the tree
	OBJECT_MATERIAL boxMaterial;
	boxMaterial.diffuseColor = glm::vec3(0.08f, 0.07f, 0.05f);       // Dark painted wood color
	boxMaterial.specularColor = glm::vec3(0.2f, 0.2f, 0.2f);         // Very subtle grey highlights
	boxMaterial.shininess = 1.0f;                                    // Very little sheen
	boxMaterial.tag = "box";                                           
	m_objectMaterials.push_back(boxMaterial);                        // Add boxMaterial to the vector of object materials

	// Plastic material for the tree base light yellow
	OBJECT_MATERIAL plasticMaterial;
	plasticMaterial.diffuseColor = glm::vec3(0.72f, 0.77f, 0.628f);  // Dull Yellowish-White
	plasticMaterial.specularColor = glm::vec3(0.86f, 0.87f, 0.70f);  // Light yellow/off-white mild highlights
	plasticMaterial.shininess = 0.05f;	                             // Very little sheen
	plasticMaterial.tag = "plastic";
	m_objectMaterials.push_back(plasticMaterial);                    // Add plasticMaterial to the vector of object materials

	// White plastic material for the tree (highly relfective)
	OBJECT_MATERIAL treeMaterial;
	treeMaterial.diffuseColor = glm::vec3(0.75f, 0.75f, 0.75f);      // Grey diffuse color
	treeMaterial.specularColor = glm::vec3(0.85f, 0.85f, 0.85f);     // Silver highlights
	treeMaterial.shininess = 25.0f;                                  // The tree is reflective and sparkly
	treeMaterial.tag = "tree";
	m_objectMaterials.push_back(treeMaterial);                       // Add treeMaterial to the vector of object materials

	// White plastic material for Golden Snitch plastic dome
	OBJECT_MATERIAL domeMaterial;
	domeMaterial.diffuseColor = glm::vec3(0.7f, 0.7f, 0.7f);         // Grey
	domeMaterial.specularColor = glm::vec3(1.0f, 1.0f, 1.0f);        // White highlights
	domeMaterial.shininess = 85.0f;                                  // The dome is less reflective than the glass
	domeMaterial.tag = "dome";
	m_objectMaterials.push_back(domeMaterial);                       // Add domeMaterial to the vector of object materials

	// Non-reflective white material for the inner base of the golden snitch dome
	OBJECT_MATERIAL paperMaterial;
	paperMaterial.diffuseColor = glm::vec3(0.87f, 0.87f, 0.87f);     // Slightly muted white
	paperMaterial.specularColor = glm::vec3(0.98f, 0.98f, 0.98f);    // White highlights
	paperMaterial.shininess = 0.5f;                                  // Very little sheen
	paperMaterial.tag = "paper";
	m_objectMaterials.push_back(paperMaterial);                      // Add paperMaterial to the vector of object materials

	// Metal material (gold) for the Golden Snitch Sphere
	OBJECT_MATERIAL goldMaterial;
	goldMaterial.diffuseColor = glm::vec3(0.75f, 0.55f, 0.06f);      // Gold, similar to texture color
	goldMaterial.specularColor = glm::vec3(1.000f, 0.980f, 0.804f);  // Similar to the main color for colored highlights
	goldMaterial.shininess = 40.0f;                                  // Soft reflections/highlights
	goldMaterial.tag = "gold";
	m_objectMaterials.push_back(goldMaterial);                       // Add goldMaterial to the vector of object materials

	// Metal (silver) for the Golden Snitch wings
	OBJECT_MATERIAL silverMaterial;
	silverMaterial.diffuseColor = glm::vec3(0.75f, 0.75f, 0.75f);    // Light grey
	silverMaterial.specularColor = glm::vec3(1.0f, 1.0f, 1.0f);      // Dull white highlights
	silverMaterial.shininess = 80.0f;                                // Less reflective than the other metallic colored materials
	silverMaterial.tag = "silver";
	m_objectMaterials.push_back(silverMaterial);                     // Add silverMaterial to the vector of object materials

	// White sparkly plastic for the candy cane tinsel
	OBJECT_MATERIAL tinselMaterial;
	tinselMaterial.diffuseColor = glm::vec3(1.0f, 0.75f, 0.76f);     // Pink
	tinselMaterial.specularColor = glm::vec3(0.96f, 0.901f, 0.921f); // Light off-white/pink mild highlights
	tinselMaterial.shininess = 0.2f;	                             // Very little sheen
	tinselMaterial.tag = "tinsel";
	m_objectMaterials.push_back(tinselMaterial);                     // Add tinselMaterial to the vector of object materials

	// Red plastic for the candy cane bow
	OBJECT_MATERIAL bowMaterial;
	bowMaterial.diffuseColor = glm::vec3(0.698f, 0.133f, 0.133f);    // Darker red
	bowMaterial.specularColor = glm::vec3(0.96f, 0.088f, 0.335f);    // Lighter red mild highlights
	bowMaterial.shininess = 10.0f;	                                 // Very mild sheen
	bowMaterial.tag = "bow";
	m_objectMaterials.push_back(bowMaterial);                        // Add bowMaterial to the vector of object materials

	// Dark metal for the sword handle
	OBJECT_MATERIAL swordMaterial;
	swordMaterial.diffuseColor = glm::vec3(0.41f, 0.41f, 0.41f);     // Mid grey
	swordMaterial.specularColor = glm::vec3(0.73f, 0.73f, 0.73f);    // Lighter grey mild highlights
	swordMaterial.shininess = 0.75f;	                             // Very little sheen
	swordMaterial.tag = "sword";
	m_objectMaterials.push_back(swordMaterial);                      // Add swordMaterial to the vector of object materials

	// Yellow higher sheen plastic for the light switch
	OBJECT_MATERIAL switchMaterial;
	switchMaterial.diffuseColor = glm::vec3(0.89f, 0.87f, 0.83f);    // Yellowish White
	switchMaterial.specularColor = glm::vec3(0.97f, 0.9f, 0.8f);     // Light yellow/off-white highlights
	switchMaterial.shininess = 7.5f;	                             // Very mild sheen
	switchMaterial.tag = "switch";
	m_objectMaterials.push_back(switchMaterial);                     // Add switchMaterial to the vector of object materials
}

/***********************************************************
 *  SetupSceneLights()
 *
 *  This method is called to add and configure the light
 *  sources for the 3D scene.  There are up to 4 light sources.
 ***********************************************************/
void SceneManager::SetupSceneLights()
{
	// this line of code is NEEDED for telling the shaders to render 
	// the 3D scene with custom lighting, if no light sources have
	// been added then the display window will be black - to use the 
	// default OpenGL lighting then comment out the following line
	m_pShaderManager->setBoolValue(g_UseLightingName, true);

	/*** STUDENTS - add the code BELOW for setting up light sources ***/
	/*** Up to four light sources can be defined. Refer to the code ***/
	/*** in the OpenGL Sample for help                              ***/

	// Directional lighting 
	m_pShaderManager->setVec3Value("directionalLight.direction", 0.0f, -7.5f, -11.0f);  // Light hits front top of scene
	m_pShaderManager->setVec3Value("directionalLight.ambient", 0.07f, 0.07f, 0.06f);    // Light has a light yellow tint
	m_pShaderManager->setVec3Value("directionalLight.diffuse", 1.0f, 1.0f, 0.878f);     // Main body color of the light (slight yellow)
	m_pShaderManager->setVec3Value("directionalLight.specular", 0.07f, 0.07f, 0.07f);   // Dull specular highlights - any brighter and objects are washed out
	m_pShaderManager->setBoolValue("directionalLight.bActive", true);

	// Point Light 1- Lantern - white light
	m_pShaderManager->setVec3Value("pointLights[0].position", 17.5f, 12.2f, 1.0);       // Light is positioned at front right corner of scene
	m_pShaderManager->setVec3Value("pointLights[0].ambient", 0.06f, 0.06f, 0.06f);      // Grey - dull, if it's too bright, objects are washed out
	m_pShaderManager->setVec3Value("pointLights[0].diffuse", 0.3f, 0.3f, 0.3f);         // Light grey
	m_pShaderManager->setVec3Value("pointLights[0].specular", 0.4f, 0.4f, 0.4f);        // Lighter grey specular highlights
	m_pShaderManager->setBoolValue("pointLights[0].bActive", true);

	// Point Light 2- white light (for extra light on the left side of the scene)
	m_pShaderManager->setVec3Value("pointLights[1].position", -19.0f, 12.2f, -1.0);     // Light is positioned at left side of scene
	m_pShaderManager->setVec3Value("pointLights[1].ambient", 0.05f, 0.05f, 0.05f);      // Grey - dull to ensure clarity 
	m_pShaderManager->setVec3Value("pointLights[1].diffuse", 0.4f, 0.4f, 0.4f);         // Dull grey
	m_pShaderManager->setVec3Value("pointLights[1].specular", 0.2f, 0.2f, 0.2f);        // Dull highlights
	m_pShaderManager->setBoolValue("pointLights[1].bActive", true);


	// Spotlight for the lava lamp (I tried a point light but without the ability to edit
	// the attenuation, the light was overtaking the scene too much)
	m_pShaderManager->setVec3Value("spotLight.position", -15.0f, 6.0f, -6.0f);          // Place spotlight inside lava lamp 
	m_pShaderManager->setVec3Value("spotLight.direction", 0.0f, -1.0f, 0.0f);           // Point the spotlight up
	m_pShaderManager->setVec3Value("spotLight.ambient", 0.1f, 0.02f, 0.07f);            // Base light color
	m_pShaderManager->setVec3Value("spotLight.diffuse", 1.0f, 0.2f, 0.7f);              // Main light intensity
	m_pShaderManager->setVec3Value("spotLight.specular", 1.0f, 0.7f, 0.9f);             // Intensity of highlights
	m_pShaderManager->setFloatValue("spotLight.constant", 1.0f);                        // Attenuation constant 
	m_pShaderManager->setFloatValue("spotLight.linear", 0.03f);                         // Attenuation linear
	m_pShaderManager->setFloatValue("spotLight.quadratic", 0.005f);                     // Attenuation quadratic
	m_pShaderManager->setFloatValue("spotLight.cutOff", glm::cos(glm::radians(45.0f)));       // Inner cone cut off
	m_pShaderManager->setFloatValue("spotLight.outerCutOff", glm::cos(glm::radians(60.0f)));  // Outer cone cut off
	m_pShaderManager->setBoolValue("spotLight.bActive", true);
}

/***********************************************************
 *  PrepareScene()
 *
 *  This method is used for preparing the 3D scene by loading
 *  the shapes, textures in memory to support the 3D scene 
 *  rendering
 ***********************************************************/
void SceneManager::PrepareScene()
{
	// Load the textures for the 3D scene
	LoadSceneTextures();
	// Define materials
	DefineObjectMaterials();
	// Add and define light sources for the scene
	SetupSceneLights();

	// only one instance of a particular mesh needs to be
	// loaded in memory no matter how many times it is drawn
	// in the rendered 3D scene

	// Plane: Table, Wall, and Painting
	m_basicMeshes->LoadPlaneMesh();
	// Tapered Cylinder: Lava Lamp and Tree Base
	m_basicMeshes->LoadTaperedCylinderMesh();
	// Box: Tree Stand, Sword Holder, and light switch
	m_basicMeshes->LoadBoxMesh();
	// Pyramid3: Sword Blade (Squashed 3-sided pyramid)
	m_basicMeshes->LoadPyramid3Mesh();
	// Cylinder: Candle and Golden Snitch dome
	m_basicMeshes->LoadCylinderMesh();
	// Torus: Tops of Candy Cane Decoration
	m_basicMeshes->LoadTorusMesh();
	// Sphere: Golden Snitch and the Golden Snitch dome top
	m_basicMeshes->LoadSphereMesh();
	// Prism: Golden Snitch Wings (flattened prisms)
	m_basicMeshes->LoadPrismMesh();
	// Cone: Decorative Tree
	m_basicMeshes->LoadConeMesh();
}

/***********************************************************
 *  RenderScene()
 *
 *  This method is used for rendering the 3D scene by 
 *  calling the methods for rendering each object
 ***********************************************************/
void SceneManager::RenderScene()
{
	// For transparency and blending, must respect depth buffer and testing
	// by first rendering the opaque objects back to front, then rendering
	// any objects using transparency or blending back to front
	RenderTable();
	RenderBackdrop();
	RenderPainting();      // Upper back wall - opaque
	RenderCandyCane();     // Centered against back wall - opaque
	RenderLightSwitch();   // Right side back wall - opaque
	RenderCandle();        // Center - opaque
	RenderSword();         // Front left - opaque
	RenderSwordStand();    // Front left - opaque
	RenderLavaLamp();      // Back left - transparent
	RenderTree();          // Back right - blending and transparency used
	RenderGoldenSnitch();  // Front right - transparent
}

/***********************************************************
 *  RenderTable()
 *
 *  This method is used for rendering the table in the
 *  3D scene by transforming and drawing the basic 
 *  3D shapes
 ***********************************************************/
void SceneManager::RenderTable()
{
	// declare the variables for the transformations
	glm::vec3 scaleXYZ;
	float XrotationDegrees = 0.0f;
	float YrotationDegrees = 0.0f;
	float ZrotationDegrees = 0.0f;
	glm::vec3 positionXYZ;

	/*** Set needed transformations before drawing the basic mesh.  ***/
	/*** This same ordering of code should be used for transforming ***/
	/*** and drawing all the basic 3D shapes.						***/
	/******************************************************************/
	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(20.0f, 1.0f, 10.0f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(0.0f, 0.0f, 0.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the texture for the table
	SetShaderTexture("table");
	
	// Set the shader material for the table
	SetShaderMaterial("table");

	// draw the mesh with transformation values
	m_basicMeshes->DrawPlaneMesh();

	/****************************************************************/
}

/***********************************************************
 *  RenderBackdrop()
 *
 *  This method is used for rendering the background of
 *  the 3D scene by transforming and drawing the 
 *  basic 3D shapes
 ***********************************************************/
void SceneManager::RenderBackdrop()
{
	// declare the variables for the transformations
	glm::vec3 scaleXYZ;
	float XrotationDegrees = 0.0f;
	float YrotationDegrees = 0.0f;
	float ZrotationDegrees = 0.0f;
	glm::vec3 positionXYZ;

	/*** Set needed transformations before drawing the basic mesh ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(25.0f, 1.0f, 25.0f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 90.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(0.0f, 22.0f, -10.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);
	
	// Set the shader texture for the wall (stucco style paint)
	SetShaderTexture("wall");

	// Set the shader material for the wall
	SetShaderMaterial("wall");

	// draw the mesh with transformation values - this plane is used for the backdrop
	m_basicMeshes->DrawPlaneMesh();
}

/***********************************************************
 *  RenderLavaLamp()
 *
 *  This method is used for rendering the LavaLamp by 
 *  transforming and drawing the basic 3D shapes
 ***********************************************************/
void SceneManager::RenderLavaLamp()
{
	// declare the variables for the transformations
	glm::vec3 scaleXYZ;
	float XrotationDegrees = 0.0f;
	float YrotationDegrees = 0.0f;
	float ZrotationDegrees = 0.0f;
	glm::vec3 positionXYZ;

	// Draw the first tapered cylinder for the base

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(3.5f, 4.5f, 3.5f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-15.0f, 0.0f, -6.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);
	
	// Set shader texture to a galaxy pattern
	SetShaderTexture("galaxy1");

	// Set the shader material for the lava lamp base
	SetShaderMaterial("lavaLamp");

	// draw the mesh with transformation values
	m_basicMeshes->DrawTaperedCylinderMesh();
	/****************************************************************/

	// Draw the second, inverted tapered cylinder for the base

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(3.5f, 4.5f, 3.5f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 180.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-15.0f, 9.0f, -6.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set texture to galaxy image
	SetShaderTexture("galaxy1");

	// Set the shader material for the lava lamp base
	SetShaderMaterial("lavaLamp");

	// draw the mesh with transformation values
	m_basicMeshes->DrawTaperedCylinderMesh();
	/****************************************************************/

	// Draw the spheres of wax inside the glass part of the lava lamp

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	// Elongated wax sphere to mimick the wax at the top of the lava lamp
	scaleXYZ = glm::vec3(1.5f, 2.5f, 1.5f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-15.0f, 19.0f, -6.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Enable blending to allow lava lamp to appear transparent
	glEnable(GL_BLEND);

	SetShaderColor(0.9, 0.3, 0.95, 1.0);  // Purple

	// draw the mesh with transformation values
	m_basicMeshes->DrawSphereMesh();
	/****************************************************************/

	// Draw another wax sphere

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	// Slightly elongated for a more realistic, drip-like look
	scaleXYZ = glm::vec3(1.0f, 1.25f, 1.0f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-14.0f, 14.5f, -6.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	SetShaderColor(0.9, 0.3, 0.95, 1.0);  // Purple

	// draw the mesh with transformation values
	m_basicMeshes->DrawSphereMesh();
	/****************************************************************/

	// Draw another wax sphere

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.5f, 0.5f, 0.5f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-16.0f, 12.5f, -6.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	SetShaderColor(0.9, 0.3, 0.95, 1.0);  // Purple

	// draw the mesh with transformation values
	m_basicMeshes->DrawSphereMesh();
	/****************************************************************/

	// Draw another wax sphere

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.4f, 0.4f, 0.4f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-13.0f, 10.0f, -6.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	SetShaderColor(0.9, 0.3, 0.95, 1.0);  // Purple

	// draw the mesh with transformation values
	m_basicMeshes->DrawSphereMesh();
	/****************************************************************/

	// Draw the final wax sphere

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.7f, 0.9f, 0.7f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-17.0f, 10.5f, -6.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	SetShaderColor(0.9, 0.3, 0.95, 1.0);  // Purple

	// draw the mesh with transformation values
	m_basicMeshes->DrawSphereMesh();
	/****************************************************************/

	// Draw the glass portion of the lava lamp

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(3.5f, 13.5f, 3.5f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-15.0f, 9.0f, -6.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	SetShaderColor(0.80, 0.078, 0.95, 0.5);  // Purple-pink with Transparency

	// Set the shader material
	SetShaderMaterial("glass");

	// draw the mesh with transformation values
	m_basicMeshes->DrawTaperedCylinderMesh();
	/****************************************************************/

	// Draw the final cylindrical top for the lava lamp

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(2.05f, 3.5f, 2.05f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-15.0f, 21.5f, -6.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	SetShaderTexture("galaxy1");

	// Set the shader material for the lava lamp base top
	SetShaderMaterial("lavaLamp");

	// draw the mesh with transformation values
	m_basicMeshes->DrawTaperedCylinderMesh();

	// Disable blending
	glDisable(GL_BLEND);
	/****************************************************************/
}

/***********************************************************
 *  RenderSwordStand() 
 *
 *  This method is used for rendering the sword stand by 
 *  transforming and drawing the basic 3D shapes
 ***********************************************************/
void SceneManager::RenderSwordStand()
{
	// declare the variables for the transformations
	glm::vec3 scaleXYZ;
	float XrotationDegrees = 0.0f;
	float YrotationDegrees = 0.0f;
	float ZrotationDegrees = 0.0f;
	glm::vec3 positionXYZ;

	// Draw the first box for the stand  -- horizontal back

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(2.658f, 0.8f, 0.8f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = -20.8473f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh 
	positionXYZ = glm::vec3(-12.89f, 0.4f, 3.902f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the texture 
	SetShaderTexture("pine");

	// Set the shader material 
	SetShaderMaterial("wood");

	// draw the mesh with transformation values
	m_basicMeshes->DrawBoxMesh();
	/****************************************************************/

	// Draw vertical box for the stand

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh -- vertical back left
	scaleXYZ = glm::vec3(0.8f, 2.37f, 0.8f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = -110.8f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-14.5f, 1.189f, 3.290f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the texture 
	SetShaderTexture("pine");

	// Set the shader material 
	SetShaderMaterial("wood");

	// draw the mesh with transformation values
	m_basicMeshes->DrawBoxMesh();
	/****************************************************************/

	// Draw a second vertical box for the stand

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh -- vertical back right
	scaleXYZ = glm::vec3(0.8f, 2.37f, 0.8f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = -290.8f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-11.27997f, 1.189f, 4.5113f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the texture 
	SetShaderTexture("pine");

	// Set the shader material 
	SetShaderMaterial("wood");

	// draw the mesh with transformation values
	m_basicMeshes->DrawBoxMesh();
	/****************************************************************/

	// Draw the second box for the stand

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh -- horizontal left
	scaleXYZ = glm::vec3(3.25f, 0.785f, 0.8f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = -110.8f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-15.026109f, 1.985f, 4.675f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the texture 
	SetShaderTexture("pine");

	// Set the shader material 
	SetShaderMaterial("wood");

	// draw the mesh with transformation values
	m_basicMeshes->DrawBoxMesh();
	/****************************************************************/

	// Draw the third box for the stand

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh  -- horizontal right
	scaleXYZ = glm::vec3(3.25f, 0.785f, 0.8f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = -290.8f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-11.80749f, 1.985f, 5.9f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the texture 
	SetShaderTexture("pine");

	// Set the shader material 
	SetShaderMaterial("wood");

	// draw the mesh with transformation values
	m_basicMeshes->DrawBoxMesh();
	/****************************************************************/

	// Draw the fourth box for the stand

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh - vertical front left
	scaleXYZ = glm::vec3(0.8f, 2.78f, 0.8f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = -110.8f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-15.745f, 1.39f, 6.5681f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the texture 
	SetShaderTexture("pine");

	// Set the shader material 
	SetShaderMaterial("wood");

	// draw the mesh with transformation values
	m_basicMeshes->DrawBoxMesh();
	/****************************************************************/

	// Draw the fifth box for the stand

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh - vertical front right
	scaleXYZ = glm::vec3(0.8f, 2.78f, 0.8f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = -290.8f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh 
	positionXYZ = glm::vec3(-12.525f, 1.39f, 7.79365f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the texture 
	SetShaderTexture("pine");

	// Set the shader material 
	SetShaderMaterial("wood");

	// draw the mesh with transformation values
	m_basicMeshes->DrawBoxMesh();
	/****************************************************************/

	// Draw the final box for the stand

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh  -- horizontal front
	scaleXYZ = glm::vec3(2.6537f, 0.8f, 0.8f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = -20.8473f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh 
	positionXYZ = glm::vec3(-14.138f, 2.38f, 7.1789f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the texture 
	SetShaderTexture("pine");

	// Set the shader material 
	SetShaderMaterial("wood");

	// draw the mesh with transformation values
	m_basicMeshes->DrawBoxMesh();
	/****************************************************************/
}

/***********************************************************
 *  RenderSword()
 *
 *  This method is used for rendering the sword by 
 *  transforming and drawing the basic 3D shapes
 ***********************************************************/
void SceneManager::RenderSword()
{
	// declare the variables for the transformations
	glm::vec3 scaleXYZ;
	float XrotationDegrees = 0.0f;
	float YrotationDegrees = 0.0f;
	float ZrotationDegrees = 0.0f;
	glm::vec3 positionXYZ;

	// Draw the handle cylinder

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.27f, 3.0f, 0.27f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = -47.5f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = -31.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-14.65f, 0.46f, 8.1f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the texture 
	SetShaderTexture("sword");

	// Reset texture scale from last change
	SetTextureUVScale(1.0f, 1.0f);

	// Set the shader material 
	SetShaderMaterial("sword");

	// draw the mesh with transformation values
	m_basicMeshes->DrawCylinderMesh();
	/****************************************************************/

	// Draw the half sphere for the rounded bottom of the handle

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.271f, 0.39f, 0.271f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 132.5f;  // Flip upside down and angle up
	YrotationDegrees = 0.0f;   
	ZrotationDegrees = -31.0f;  // Angle towards right slightly

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-14.65f, 0.46f, 8.1f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the texture 
	SetShaderTexture("sword");

	// Set the shader material 
	SetShaderMaterial("sword");

	// draw the mesh with transformation values
	m_basicMeshes->DrawHalfSphereMesh();
	/****************************************************************/

	// Draw the handle base -- tapered cylinder transition

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.6f, 0.67f, 0.18f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = -120.5f;   // Turn horizontal
	YrotationDegrees = 155.0f;    // Turn so smaller end is facing camera
	ZrotationDegrees = 0.0f;      // Angle right

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-13.39f, 2.499f, 5.43f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the texture 
	SetShaderTexture("sword");

	// Set the shader material 
	SetShaderMaterial("sword");

	// draw the mesh with transformation values
	m_basicMeshes->DrawTaperedCylinderMesh();
	/****************************************************************/

	// Draw the handle base - torus to hide rough transition

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.315f, 0.275f, 0.205f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 31.25f;
	YrotationDegrees = -25.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-13.6226f, 2.195f, 5.9399f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the texture 
	SetShaderTexture("sword");

	// Set the shader material 
	SetShaderMaterial("sword");

	// draw the mesh with transformation values
	m_basicMeshes->DrawTorusMesh();
	/****************************************************************/

	// Draw the handle base - flattened cylinder

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.599f, 0.58f, 0.181f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = -59.3f;
	YrotationDegrees = -25.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-13.392f, 2.498f, 5.432f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the texture 
	SetShaderTexture("sword");

	// Set the shader material 
	SetShaderMaterial("sword");

	// draw the mesh with transformation values
	m_basicMeshes->DrawCylinderMesh();
	/****************************************************************/

	// Draw handle left side

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.13f, 1.62f, 0.13f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = -20.00f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 90.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-13.679f, 2.51f, 5.277f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the texture 
	SetShaderTexture("sword");

	// Set the shader material 
	SetShaderMaterial("sword");

	// draw the mesh with transformation values
	m_basicMeshes->DrawCylinderMesh();
	/****************************************************************/

	// Draw handle right side

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.13f, 1.62f, 0.13f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 20.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 270.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-13.1025f, 2.51f, 5.55f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the texture 
	SetShaderTexture("sword");

	// Set the shader material 
	SetShaderMaterial("sword");

	// draw the mesh with transformation values
	m_basicMeshes->DrawCylinderMesh();
	/****************************************************************/

	// Draw half sphere left handle end

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.13f, 0.13f, 0.13f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = -20.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 90.0f;

	// set the XYZ position for the mesh 
	positionXYZ = glm::vec3(-15.1867f, 2.51f, 4.727f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the texture 
	SetShaderTexture("sword");

	// Set the shader material 
	SetShaderMaterial("sword");

	// draw the mesh with transformation values
	m_basicMeshes->DrawHalfSphereMesh();
	/****************************************************************/

	// Draw half sphere right handle end

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.13f, 0.13f, 0.13f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 20.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = -90.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-11.5781f, 2.51f, 6.105f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the texture 
	SetShaderTexture("sword");

	// Set the shader material 
	SetShaderMaterial("sword");

	// draw the mesh with transformation values
	m_basicMeshes->DrawHalfSphereMesh();
	/****************************************************************/

	// Draw blade - pyramid3
	
	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(1.05f, 10.5f, 0.223f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 53.5f;
	YrotationDegrees = 155.0f;   // Turn around so the smaller sides face up
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-11.429f, 5.925f, 1.225f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the blade color 
	SetShaderColor(0.863, 0.863, 0.863, 1);  // Grey/Silver

	// Set the shader material 
	SetShaderMaterial("silver");

	// draw the mesh with transformation values
	m_basicMeshes->DrawPyramid3Mesh();
	/****************************************************************/
}

/***********************************************************
 *  RenderCandyCane()
 *
 *  This method is used for rendering the candy cane
 *  decoration by transforming and drawing the basic 3D 
 *  shapes
 ***********************************************************/
void SceneManager::RenderCandyCane()
{
	// declare the variables for the transformations
	glm::vec3 scaleXYZ;
	float XrotationDegrees = 0.0f;
	float YrotationDegrees = 0.0f;
	float ZrotationDegrees = 0.0f;
	glm::vec3 positionXYZ;

	// Draw the half sphere foot for the first candy cane

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.6f, 0.485f, 0.6f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 180.0f;
	YrotationDegrees = -90.0f;
	ZrotationDegrees = -22.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-5.00f, 0.5f, -9.4f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	SetShaderTexture("tinsel");

	// Set the shader material for 
	SetShaderMaterial("tinsel");

	// draw the mesh with transformation values
	m_basicMeshes->DrawHalfSphereMesh();
	/****************************************************************/

	// Draw the cylindrical stem/base of the first candy cane

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.6f, 11.0f, 0.6f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 22.0f;  // Angle inwards
	YrotationDegrees = 90.0f;  // Turn to face the right
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-5.0f, 0.5f, -9.4f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	SetShaderTexture("tinsel");

	// Set the shader material for 
	SetShaderMaterial("tinsel");

	// draw the mesh with transformation values
	m_basicMeshes->DrawCylinderMesh();
	/****************************************************************/

	// Draw half torus for top of the first candy cane

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(2.0f, 2.5f, 2.0f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = -22.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(0.974f, 9.95f, -9.4f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	SetShaderTexture("tinsel");

	// Set the shader material for 
	SetShaderMaterial("tinsel");

	// draw the mesh with transformation values
	m_basicMeshes->DrawHalfTorusMesh();
	/****************************************************************/

	// Draw the half sphere foot for the second candy cane

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.6f, 0.485f, 0.6f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 180.0f;  // Flip so flat part is the top
	YrotationDegrees = 43.0f;   // Turn around to better match the tinsel texture
	ZrotationDegrees = 22.0f;   // Angle upward to fit onto cylinder

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(2.00f, 0.5f, -9.4f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	SetShaderTexture("tinsel");

	// Set the shader material for 
	SetShaderMaterial("tinsel");

	// draw the mesh with transformation values
	m_basicMeshes->DrawHalfSphereMesh();
	/****************************************************************/

	// Draw the cylindrical stem/base of the second candy cane

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.6f, 11.0f, 0.6f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = -22.0f;
	YrotationDegrees = -270.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(2.0f, 0.5f, -9.4f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	SetShaderTexture("tinsel");

	// Set the shader material for 
	SetShaderMaterial("tinsel");

	// draw the mesh with transformation values
	m_basicMeshes->DrawCylinderMesh();
	/****************************************************************/

	// Draw second half torus for top of second candy cane
	
	/*** Set needed transformations before drawing the basic mesh.  ***/

	scaleXYZ = glm::vec3(2.0f, 2.5f, 2.0f);

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(2.0f, 2.5f, 2.0f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 22.0f;  // Angle down

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-3.974f, 9.95f, -9.4f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	SetShaderTexture("tinsel");

	// Set the shader material for 
	SetShaderMaterial("tinsel");

	// draw the mesh with transformation values
	m_basicMeshes->DrawHalfTorusMesh();
	/****************************************************************/

	// Draw halfsphere for rounded tip of first candy cane

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.602f, 0.5f, 0.602f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 180.0f;   // Flip so flat part is the top
	YrotationDegrees = 105.0f;   // Turn texture to better match
	ZrotationDegrees = -22.0f;   // Angle to the right

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(2.828f, 9.2f, -9.4f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	SetShaderTexture("tinsel");

	// Set the shader material for 
	SetShaderMaterial("tinsel");

	// draw the mesh with transformation values
	m_basicMeshes->DrawHalfSphereMesh();
	/****************************************************************/

	// Draw halfsphere for rounded tip of second candy cane

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.602f, 0.5f, 0.602f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 180.0f;   // Flip so flat part is the top
	YrotationDegrees = 50.0f;    // Turn texture to better match
	ZrotationDegrees = 22.0f;    // Angle to the left

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-5.828f, 9.2f, -9.4f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	SetShaderTexture("tinsel");

	// Set the shader material for 
	SetShaderMaterial("tinsel");

	// draw the mesh with transformation values
	m_basicMeshes->DrawHalfSphereMesh();
	/****************************************************************/

	// Draw left part of bow

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(3.0f, 0.3f, 3.2f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 90.0f;   // Point down - flip the prism so it is vertical
	YrotationDegrees = 0.0f;    
	ZrotationDegrees = 90.0f;   // Point to side - flip the prism so it is facing the right

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-1.99f, 9.85f, -8.6f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the shader texture for the bow
	SetShaderTexture("bow");

	// Increase tiling
	SetTextureUVScale(0.5f, 0.5f);

	// Set the shader material for the bow
	SetShaderMaterial("bow");

	// draw the mesh with transformation values
	m_basicMeshes->DrawPrismMesh();
	/****************************************************************/

	// Draw right part of bow

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(3.0f, 0.3f, 3.2f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 90.0f;   // Point down - flip the prism so it is vertical
	YrotationDegrees = 0.0f;
	ZrotationDegrees = -90.0f;  // Point to side - flip the prism so it is facing the left

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(-1.01f, 9.85f, -8.6f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the shader texture for the bow
	SetShaderTexture("bow");

	// Increase tiling
	SetTextureUVScale(0.5f, 0.5f);

	// Set the shader material for the bow
	SetShaderMaterial("bow");

	// draw the mesh with transformation values
	m_basicMeshes->DrawPrismMesh();
}

/***********************************************************
 *  RenderCandle()
 *
 *  This method is used for rendering the candle by
 *  transforming and drawing the basic 3D shapes
 ***********************************************************/
void SceneManager::RenderCandle()
{
	// declare the variables for the transformations
	glm::vec3 scaleXYZ;
	float XrotationDegrees = 0.0f;
	float YrotationDegrees = 0.0f;
	float ZrotationDegrees = 0.0f;
	glm::vec3 positionXYZ;

	// Draw the cylindrical candle

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(3.5f, 7.0f, 3.5f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(0.0f, 0.0f, -1.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	SetShaderColor(0.25, 0.25, 0.25, 1);  // Black

	// Set the shader material for the candle body
	SetShaderMaterial("ceramic");

	// draw the mesh with transformation values
	m_basicMeshes->DrawCylinderMesh();
	/****************************************************************/

	// Draw the cylindrical top of the candle

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(3.5f, 0.5f, 3.5f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(0.0f, 7.0f, -1.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the texture for the candle lid
	SetShaderTexture("pine");

	// Set the shader material for the candle lid
	SetShaderMaterial("wood");

	// draw the mesh with transformation values
	m_basicMeshes->DrawCylinderMesh();
	/****************************************************************/

	// Draw the leather candle tag

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(1.5f, 5.5f, 0.3f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = -45.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(0.0f, 7.5f, -1.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the texture for the candle lid tag
	SetShaderTexture("leather");

	// Set the shader material for the candle lid tag
	SetShaderMaterial("leather");

	// draw the mesh with transformation values
	m_basicMeshes->DrawBoxMesh();
}

/***********************************************************
 *  RenderTree()
 *
 *  This method is used for rendering the tree by 
 *  transforming and drawing the basic 3D shapes
 ***********************************************************/
void SceneManager::RenderTree()
{
	// declare the variables for the transformations
	glm::vec3 scaleXYZ;
	float XrotationDegrees = 0.0f;
	float YrotationDegrees = 0.0f;
	float ZrotationDegrees = 0.0f;
	glm::vec3 positionXYZ;

	// Draw the box under the tree

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(4.0f, 2.0f, 4.0f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = -15.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(15.0f, 1.0f, -6.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Draw the box with background color (black painted wood)
	SetShaderTexture("box");

	// Reset the texture UV scale to original size; no tiling or stretching
	SetTextureUVScale(1.0, 1.0);

	// Set the shader material for the box
	SetShaderMaterial("box");

	// draw the mesh with transformation values
	m_basicMeshes->DrawBoxMesh();

	// Add decals to the box by enabling blend
	glEnable(GL_BLEND);

	// Set the source and destination factors for blending
	glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

	// Enable polygon offset to prevent z-fighting with depth test
	glEnable(GL_POLYGON_OFFSET_FILL);

	// Pushes decal slightly forward so it can be seen on box
	glPolygonOffset(-1.0f, -1.0f); 

	// Set the texture for the front and back decals
	SetShaderTexture("boxFront");

	// Draw the front and back sides to add the decal to the front and back sides of the box
	// This actually renders the decal for the back of box
	m_basicMeshes->DrawBoxMeshSide(ShapeMeshes::BoxSide::front);
	// For some reason, the "back" renders to the bottom of the box and "bottom" is the back
	// This actually renders the decal for the front of box
	m_basicMeshes->DrawBoxMeshSide(ShapeMeshes::BoxSide::bottom);

	// Set the texture for left and right side decals
	SetShaderTexture("boxSide");

	// Draw the left and ride sides to add the decal to the left and right sides of the box
	m_basicMeshes->DrawBoxMeshSide(ShapeMeshes::BoxSide::left);
	m_basicMeshes->DrawBoxMeshSide(ShapeMeshes::BoxSide::right);

	// Disable the polygon offset since all decals are now properly rendered
	glDisable(GL_POLYGON_OFFSET_FILL);

	// Disable blend
	glDisable(GL_BLEND);
	/****************************************************************/

	// Draw the cylindrical base of tree

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(1.5f, 0.3f, 1.5f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 180.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(15.0f, 2.3f, -6.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the shader color for the tree base - antique white
	SetShaderColor(0.980, 0.922, 0.843, 1);

	// Set the shader material for the tree base
	SetShaderMaterial("plastic");

	// draw the mesh with transformation values
	m_basicMeshes->DrawCylinderMesh();
	/****************************************************************/

	// Draw the tapered cylinder part of the tree's base

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(1.5f, 1.0f, 1.5f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(15.0f, 2.3f, -6.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the shader color for the tree base - antique white
	SetShaderColor(0.980,0.922, 0.843, 1);

	// Set the shader material for the treep base
	SetShaderMaterial("plastic");

	// draw the mesh with transformation values
	m_basicMeshes->DrawTaperedCylinderMesh();
	/****************************************************************/

	// Draw the inverted tapered cylinder part of the tree's base

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(1.5f, 1.0f, 1.5f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 180.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(15.0f, 3.3f, -6.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the shader color for the tree base - antique white
	SetShaderColor(0.980, 0.922, 0.843, 1);

	// Set the shader material for the tree base
	SetShaderMaterial("plastic");

	// draw the mesh with transformation values
	m_basicMeshes->DrawTaperedCylinderMesh();
	/****************************************************************/
	
	// Draw the conical part of the tree

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(2.0f, 8.0f, 2.0f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(15.0f, 3.3f, -6.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set shader color
	SetShaderColor(1.000f, 0.965f, 0.898f, 1.000f);

	// Set the shader material for the tree
	SetShaderMaterial("tree");

	// Complete the first draw for the base color
	m_basicMeshes->DrawConeMesh();

	// Enable blend to apply the semi-transparent texture over the base color
	glEnable(GL_BLEND);

	// Set the source and destination factors for blending
	glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

	// Enable polygon offset to prevent z-fighting with depth test
	glEnable(GL_POLYGON_OFFSET_FILL);

	// Pushes texture slightly forward so it can be seen on the cone
	glPolygonOffset(-0.5f, -0.5f);

	// Set the texture for the tree
	SetShaderTexture("tree");

	// Set the shader material for the tree
	SetShaderMaterial("tree");

	// draw the mesh with transformation values
	m_basicMeshes->DrawConeMesh();

	// Disable the polygon offset since the texture is now properly rendered
	glDisable(GL_POLYGON_OFFSET_FILL);

	// Disable blend
	glDisable(GL_BLEND);
	/****************************************************************/
}

/***********************************************************
 *  RenderGoldenSnitch()
 *
 *  This method is used for rendering the Golden Snitch by 
 *  transforming and drawing the basic 3D shapes
 ***********************************************************/
void SceneManager::RenderGoldenSnitch()
{
	// declare the variables for the transformations
	glm::vec3 scaleXYZ;
	float XrotationDegrees = 0.0f;
	float YrotationDegrees = 0.0f;
	float ZrotationDegrees = 0.0f;
	glm::vec3 positionXYZ;

	// Draw the cylindrical base

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(3.8f, 1.0f, 3.8f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(15.0f, 0.0f, 5.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	SetShaderColor(0.035, 0.035, 0.035, 1);  // Black

	// Set the shader material for the base
	SetShaderMaterial("ceramic");

	// draw the mesh with transformation values
	m_basicMeshes->DrawCylinderMesh();
	/****************************************************************/

	// Draw the flattened cylindrical white bottom of the display

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	// Needs to be very thin
	scaleXYZ = glm::vec3(3.8f, 0.1f, 3.8f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(15.0f, 1.0f, 5.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	SetShaderColor(1, 1, 1, 1);  // White

	// Set the shader material
	SetShaderMaterial("paper");

	// draw the mesh with transformation values
	m_basicMeshes->DrawCylinderMesh();
	/****************************************************************/

	// Draw the transparent pole to hold the Golden Snitch

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.2f, 2.0f, 0.2f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(15.0f, 1.1f, 5.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Enable blending so that the pole is appropriately transparent
	glEnable(GL_BLEND);

	SetShaderColor(1, 1, 1, 0.5);  // Transparent white

	// Set the shader material for the plastic pole
	SetShaderMaterial("dome");

	// draw the mesh with transformation values
	m_basicMeshes->DrawCylinderMesh();

	// Disable blending
	glDisable(GL_BLEND);
	/****************************************************************/

	// Draw the Golden Snitch sphere

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(1.2f, 1.2f, 1.2f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(15.0f, 4.3f, 5.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the shader texture for the Golden Snitch sphere
	SetShaderTexture("gold");

	// Reset the UVScale from the previous stretch
	SetTextureUVScale(1.0, 1.0);

	// Set the shader material for the Golden Snitch sphere
	SetShaderMaterial("gold");

	// draw the mesh with transformation values
	m_basicMeshes->DrawSphereMesh();
	/****************************************************************/

	// Draw the Golden Snitch wings - left wing

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(4.0f, 0.1f, 1.2f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = -90.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 235.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(17.7f, 6.1f, 5.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	SetShaderColor(0.863, 0.863, 0.863, 1);  // Grey/Silver

	// Set the shader material for the wings
	SetShaderMaterial("silver");

	// draw the mesh with transformation values
	m_basicMeshes->DrawPrismMesh();
	/****************************************************************/

	// Draw the Golden Snitch wings - right wing

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(4.0f, 0.1f, 1.2f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = -90.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 128.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(12.3f, 6.1f, 5.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	SetShaderColor(0.863, 0.863, 0.863, 1);  // Grey/Silver

	// Set the shader material for the wings
	SetShaderMaterial("silver");

	// draw the mesh with transformation values
	m_basicMeshes->DrawPrismMesh();
	/****************************************************************/

	// Draw the cylindrical part of the dome

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(3.8f, 7.9f, 3.8f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(15.0f, 1.1f, 5.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);


	// Enable blending so that the dome is transparent
	glEnable(GL_BLEND);

	SetShaderColor(1, 1, 1, 0.325);  // Transparent white

	// Set the shader material for the plastic dome
	SetShaderMaterial("dome");

	// draw the mesh with transformation values
	m_basicMeshes->DrawCylinderMesh();
	/****************************************************************/

	// Draw the spherical top part of the dome

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(3.8f, 3.0f, 3.8f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(15.0f, 9.0f, 5.0f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	SetShaderColor(1, 1, 1, 0.325);  // Transparent white

	// Set the shader material for the plastic dome
	SetShaderMaterial("dome");

	// draw the mesh with transformation values
	m_basicMeshes->DrawHalfSphereMesh();

	// Disable blend
	glDisable(GL_BLEND);
	/****************************************************************/
}

/***********************************************************
 *  RenderLightSwitch()
 *
 *  This method is used for rendering the light switch on
 *  the wall by transforming and drawing the basic 3D 
 *  shapes
 ***********************************************************/
void SceneManager::RenderLightSwitch()
{
	// declare the variables for the transformations
	glm::vec3 scaleXYZ;
	float XrotationDegrees = 0.0f;
	float YrotationDegrees = 0.0f;
	float ZrotationDegrees = 0.0f;
	glm::vec3 positionXYZ;

	// Draw a box for the light switch

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(5.5f, 8.0f, 0.2f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(9.0f, 11.0f, -9.8f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the shader color for the light switch box
	SetShaderColor(0.980f, 0.922f, 0.843f, 1.000f);  // Antique White

	// Set the shader material for the light switch
	SetShaderMaterial("switch");

	// draw the mesh with transformation values
	m_basicMeshes->DrawBoxMesh();
	/****************************************************************/
	
	// Draw a smaller box for the toggle opening

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.7f, 1.5f, 0.1f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(9.0f, 11.0f, -9.7f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the shader color for the light switch box
	SetShaderColor(0.85f, 0.85f, 0.85f, 1.000f);  // Grey

	// Set the shader material for the toggle opening
	SetShaderMaterial("box");

	// draw the mesh with transformation values
	m_basicMeshes->DrawBoxMesh();
	/****************************************************************/

	// Draw a smaller box for the toggle

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.5f, 1.0f, 0.5f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 115.0f;  // Horizontal orientation facing slightly downwards
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	// Set the toggle into the cover box by 0.1 (z) for realism
	positionXYZ = glm::vec3(9.0f, 10.6f, -9.3f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the shader color for the light switch box  
	SetShaderColor(0.980f, 0.922f, 0.843f, 1.000f);  // Antique White

	// Set the shader material for the light switch
	SetShaderMaterial("plastic");

	// draw the mesh with transformation values
	m_basicMeshes->DrawBoxMesh();
	/****************************************************************/
	
	// Draw a half sphere for the top screw

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.25f, 0.15f, 0.25f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 90.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(9.0f, 13.0f, -9.7f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the shader color for the light switch box
	SetShaderColor(0.941f, 0.941f, 0.941f, 1.000f);  // Light grey

	// Set the shader material for the light switch
	SetShaderMaterial("silver");

	// draw the mesh with transformation values
	m_basicMeshes->DrawHalfSphereMesh();
	/****************************************************************/

	// Draw the second half sphere for the bottom screw

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(0.25f, 0.15f, 0.25f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 90.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(9.0f, 9.0f, -9.7f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the shader color for the light switch box
	SetShaderColor(0.941f, 0.941f, 0.941f, 1.000f);  // Light grey

	// Set the shader material for the light switch
	SetShaderMaterial("silver");

	// draw the mesh with transformation values
	m_basicMeshes->DrawHalfSphereMesh();
	/****************************************************************/
}

/***********************************************************
 *  RenderPainting()
 *
 *  This method is used for rendering the painting on the 
 *  wall by transforming and drawing the basic 3D shapes
 ***********************************************************/
void SceneManager::RenderPainting()
{
	// declare the variables for the transformations
	glm::vec3 scaleXYZ;
	float XrotationDegrees = 0.0f;
	float YrotationDegrees = 0.0f;
	float ZrotationDegrees = 0.0f;
	glm::vec3 positionXYZ;

	// Draw the frame

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(21.0f, 17.0f, 0.4f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 0.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(0.0f, 35.0f, -9.6f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set shader texture
	SetShaderTexture("gold");

	// Stretch texture
	SetTextureUVScale(0.5f, 0.5f);

	// Set the shader material for the frame
	SetShaderMaterial("gold");

	// draw the mesh with transformation values
	m_basicMeshes->DrawBoxMesh();
	/****************************************************************/

	// Draw the plane for the painted portion of the image

	/*** Set needed transformations before drawing the basic mesh.  ***/

	// set the XYZ scale for the mesh
	scaleXYZ = glm::vec3(10.0f, 1.0f, 8.0f);

	// set the XYZ rotation for the mesh
	XrotationDegrees = 90.0f;
	YrotationDegrees = 0.0f;
	ZrotationDegrees = 0.0f;

	// set the XYZ position for the mesh
	positionXYZ = glm::vec3(0.0f, 35.0f, -9.1f);

	// set the transformations into memory to be used on the drawn meshes
	SetTransformations(
		scaleXYZ,
		XrotationDegrees,
		YrotationDegrees,
		ZrotationDegrees,
		positionXYZ);

	// Set the painting texture
	SetShaderTexture("painting");

	// Reset texture tile scale
	SetTextureUVScale(1.0f, 1.0f);

	// Set the shader material for picture frame plastic
	SetShaderMaterial("dome");

	// draw the mesh with transformation values
	m_basicMeshes->DrawPlaneMesh();
	/****************************************************************/
}
