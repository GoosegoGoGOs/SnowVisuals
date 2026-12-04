package com.example.snowvisuals.module.render;

import com.example.snowvisuals.compat.AuraRender;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.setting.ActionSetting;
import com.example.snowvisuals.setting.ModeSetting;
import com.example.snowvisuals.util.render.RenderStateExtension;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URLDecoder;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_10042;
import net.minecraft.class_10055;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_10444;
import net.minecraft.class_11659;
import net.minecraft.class_1306;
import net.minecraft.class_156;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_490;
import net.minecraft.class_7833;
import net.minecraft.class_811;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import org.joml.Matrix4f;

public class CustomModels extends Module {
   static final class_2960 PATRICK_MODEL = class_2960.method_60655("snowvisuals", "models/custom/patrick.gltf");
   static final class_2960 PATRICK_TEXTURE = class_2960.method_60655("snowvisuals", "textures/custom/patrick.png");
   static final String MODEL_PATRICK = "Патрик";
   static final float PATRICK_SCALE = 0.82F;
   static final float PATRICK_HEIGHT = 1.79F;
   static final float PATRICK_WIDTH = 1.33F;
   static final CustomModels$ModelDefinition PATRICK = new CustomModels$ModelDefinition("Патрик", PATRICK_MODEL, PATRICK_TEXTURE, 0.82F, 1.79F, 1.33F);
   static final Path MODELS_DIR = FabricLoader.getInstance().getGameDir().resolve("snowvisuals").resolve("models");
   static final String MODELS_SITE_URL = "https://hub.vroid.com/en/";
   static final float USER_TARGET_HEIGHT = 1.79F;
   final ModeSetting model = new ModeSetting("Модель", "Патрик", "Патрик");
   final ActionSetting addModelAction = new ActionSetting("Добавить своего персонажа", this::openAddModel);
   final ActionSetting refreshAction = new ActionSetting("Обновить список моделей", this::refreshUserModels);
   List<CustomModels$Primitive> patrick;
   boolean patrickLoadFailed;
   long patrickLastLoadAttempt;
   final Map<String, Path> userModelFiles = new LinkedHashMap<>();
   final Map<String, List<CustomModels$Primitive>> userModelCache = new HashMap<>();
   final Map<String, CustomModels$ModelDefinition> userModelDefs = new HashMap<>();
   final Set<String> userModelFailed = new HashSet<>();
   final Set<String> registeredTextures = new HashSet<>();

   public CustomModels() {
      super("CustomModels", "Кастомные модели игроков", Category.VISUALS);
      this.addSettings(this.model);
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null && this.mc.field_1773 != null) {
         CustomModels$ModelDefinition definition = this.getDefinition();
         List<CustomModels$Primitive> activeModel = this.getModel(definition);
         if (!activeModel.isEmpty()) {
            class_4587 stack = context.matrixStack();
            class_243 camera = context.camera().method_71156();
            float tickDelta = context.tickCounter().method_60637(true);
            stack.method_22903();

            try {
               this.setupModelRenderState(definition);
               if (!this.mc.field_1690.method_31044().method_31034()
                  && this.mc.field_1724.method_5805()
                  && this.isVisibleFromCamera(this.mc.field_1724, camera, tickDelta, definition)) {
                  this.renderCustomModel(stack, context.commandQueue(), activeModel, definition, this.mc.field_1724, camera, tickDelta);
               }
            } finally {
               stack.method_22909();
            }
         }
      }
   }

   boolean isVisibleFromCamera(class_1657 player, class_243 camera, float tickDelta, CustomModels$ModelDefinition definition) {
      double x = class_3532.method_16436(tickDelta, player.field_6038, player.method_23317());
      double baseY = class_3532.method_16436(tickDelta, player.field_5971, player.method_23318());
      double z = class_3532.method_16436(tickDelta, player.field_5989, player.method_23321());
      double half = Math.max(0.22, definition.width * 0.25);

      for (class_243 point : new class_243[]{
         new class_243(x, baseY + definition.height * 0.16, z),
         new class_243(x, baseY + definition.height * 0.48, z),
         new class_243(x, baseY + definition.height * 0.8, z),
         new class_243(x + half, baseY + definition.height * 0.55, z),
         new class_243(x - half, baseY + definition.height * 0.55, z),
         new class_243(x, baseY + definition.height * 0.55, z + half),
         new class_243(x, baseY + definition.height * 0.55, z - half)
      }) {
         if (this.isPointVisible(camera, point)) {
            return true;
         }
      }

      return false;
   }

   boolean isPointVisible(class_243 camera, class_243 target) {
      class_3965 hit = this.mc.field_1687.method_17742(new class_3959(camera, target, class_3960.field_17558, class_242.field_1348, this.mc.field_1724));
      return hit != null && hit.method_17783() != class_240.field_1333 ? hit.method_17784().method_1025(camera) + 0.16 >= target.method_1025(camera) : true;
   }

   void renderCustomModel(
      class_4587 stack,
      class_11659 queue,
      List<CustomModels$Primitive> model,
      CustomModels$ModelDefinition definition,
      class_1657 player,
      class_243 camera,
      float tickDelta
   ) {
      double x = class_3532.method_16436(tickDelta, player.field_6038, player.method_23317()) - camera.field_1352;
      double y = class_3532.method_16436(tickDelta, player.field_5971, player.method_23318()) - camera.field_1351;
      double z = class_3532.method_16436(tickDelta, player.field_5989, player.method_23321()) - camera.field_1350;
      float bodyYaw = class_3532.method_17821(tickDelta, player.field_6220, player.field_6283);
      float time = (player.field_6012 + tickDelta) * 0.16F;
      float walkPhase = player.field_42108.method_48569() * 0.6662F;
      float walkAmount = class_3532.method_15363(player.field_42108.method_48570(tickDelta) * 1.35F, 0.0F, 1.0F);
      float swingProgress = player.method_6055(tickDelta);
      float attackSwing = swingProgress > 0.0F ? class_3532.method_15374(class_3532.method_15355(swingProgress) * (float) Math.PI) : 0.0F;
      boolean sneaking = player.method_5715();
      float bob = class_3532.method_15374(time * 1.7F) * 0.025F;
      if (walkAmount > 0.01F) {
         bob += Math.abs(class_3532.method_15374(walkPhase)) * 0.035F * walkAmount;
      }

      stack.method_22903();

      try {
         stack.method_22904(x, y + bob, z);
         stack.method_22907(class_7833.field_40716.rotationDegrees(180.0F - bodyYaw));
         CustomModels$Bounds bounds = this.getBounds(model);
         float scale = definition.scale;
         stack.method_22905(scale, scale, scale);
         stack.method_46416(-bounds.centerX, -bounds.minY, -bounds.centerZ);
         if (sneaking) {
            stack.method_46416(0.0F, -0.1F, 0.07F);
            stack.method_22907(class_7833.field_40714.rotationDegrees(7.5F));
            stack.method_22905(1.02F, 0.94F, 1.02F);
         }

         stack.method_22907(class_7833.field_40716.rotationDegrees(class_3532.method_15374(time) * 1.2F));
         boolean humanoid = definition == PATRICK;
         CustomModels$Primitive rightHand = humanoid ? this.findHandPrimitive(model, bounds, true) : null;
         CustomModels$Primitive leftHand = humanoid ? this.findHandPrimitive(model, bounds, false) : null;

         for (CustomModels$Primitive primitive : model) {
            stack.method_22903();

            try {
               if (humanoid) {
                  this.applyPrimitiveAnimation(stack, primitive, bounds, time, walkPhase, walkAmount, attackSwing, sneaking);
               }

               this.drawPrimitive(stack, primitive);
            } finally {
               stack.method_22909();
            }
         }

         if (rightHand != null) {
            this.renderHeldItemAttached(
               stack,
               queue,
               definition,
               rightHand,
               bounds,
               player,
               player.method_6068() == class_1306.field_6183 ? player.method_6047() : player.method_6079(),
               true,
               player.method_6068() == class_1306.field_6183 ? attackSwing : 0.0F,
               time,
               walkPhase,
               walkAmount,
               sneaking,
               0
            );
         } else {
            this.renderHeldItemFallback(
               stack,
               queue,
               definition,
               player,
               player.method_6068() == class_1306.field_6183 ? player.method_6047() : player.method_6079(),
               true,
               player.method_6068() == class_1306.field_6183 ? attackSwing : 0.0F,
               0
            );
         }

         if (leftHand != null) {
            this.renderHeldItemAttached(
               stack,
               queue,
               definition,
               leftHand,
               bounds,
               player,
               player.method_6068() == class_1306.field_6182 ? player.method_6047() : player.method_6079(),
               false,
               player.method_6068() == class_1306.field_6182 ? attackSwing : 0.0F,
               time,
               walkPhase,
               walkAmount,
               sneaking,
               1
            );
         } else {
            this.renderHeldItemFallback(
               stack,
               queue,
               definition,
               player,
               player.method_6068() == class_1306.field_6182 ? player.method_6047() : player.method_6079(),
               false,
               player.method_6068() == class_1306.field_6182 ? attackSwing : 0.0F,
               1
            );
         }
      } finally {
         stack.method_22909();
      }
   }

   CustomModels$Primitive findHandPrimitive(List<CustomModels$Primitive> model, CustomModels$Bounds bounds, boolean right) {
      CustomModels$Primitive best = null;
      float bestY = Float.MAX_VALUE;

      for (CustomModels$Primitive primitive : model) {
         float relativeX = primitive.centerX - bounds.centerX;
         boolean primitiveRight = relativeX > 0.0F;
         if (primitiveRight == right
            && !(primitive.centerY <= 0.46F)
            && !(primitive.centerY >= 1.38F)
            && !(Math.abs(relativeX) <= 0.34F)
            && primitive.minY < bestY) {
            bestY = primitive.minY;
            best = primitive;
         }
      }

      return best;
   }

   void renderHeldItemAttached(
      class_4587 stack,
      class_11659 queue,
      CustomModels$ModelDefinition definition,
      CustomModels$Primitive handPrimitive,
      CustomModels$Bounds bounds,
      class_1657 player,
      class_1799 item,
      boolean right,
      float attackSwing,
      float time,
      float walkPhase,
      float walkAmount,
      boolean sneaking,
      int seed
   ) {
      if (item != null && !item.method_7960() && this.mc.field_1687 != null) {
         float side = right ? 1.0F : -1.0F;
         stack.method_22903();

         try {
            this.applyPrimitiveAnimation(stack, handPrimitive, bounds, time, walkPhase, walkAmount, attackSwing, sneaking);
            float handX = handPrimitive.centerX + side * 0.02F;
            float handY = handPrimitive.minY - 0.1F - 0.02F * attackSwing;
            float handZ = handPrimitive.centerZ - 0.04F;
            stack.method_46416(handX, handY, handZ);
            stack.method_22907(class_7833.field_40714.rotationDegrees(-90.0F));
            stack.method_22907(class_7833.field_40716.rotationDegrees(180.0F));
            stack.method_46416(side * 0.04F, 0.055F, -0.42F);
            stack.method_22905(0.58F, 0.58F, 0.58F);
            this.renderHeldItem(stack, queue, player, item, right, seed);
         } finally {
            this.setupModelRenderState(definition);
            stack.method_22909();
         }
      }
   }

   void renderHeldItemFallback(
      class_4587 stack,
      class_11659 queue,
      CustomModels$ModelDefinition definition,
      class_1657 player,
      class_1799 item,
      boolean right,
      float attackSwing,
      int seed
   ) {
      if (item != null && !item.method_7960() && this.mc.field_1687 != null) {
         float side = right ? 1.0F : -1.0F;
         stack.method_22903();

         try {
            stack.method_46416(side * 0.49F, 0.76F - 0.03F * attackSwing, -0.18F);
            stack.method_22907(class_7833.field_40714.rotationDegrees(-90.0F));
            stack.method_22907(class_7833.field_40716.rotationDegrees(180.0F));
            stack.method_46416(side / 16.0F, 0.125F, -0.625F);
            stack.method_22905(0.62F, 0.62F, 0.62F);
            this.renderHeldItem(stack, queue, player, item, right, seed);
         } finally {
            this.setupModelRenderState(definition);
            stack.method_22909();
         }
      }
   }

   void renderHeldItem(class_4587 stack, class_11659 queue, class_1657 player, class_1799 item, boolean right, int seed) {
      class_811 displayContext = right ? class_811.field_4320 : class_811.field_4323;
      class_10444 itemState = new class_10444();
      this.mc.method_65386().method_65598(itemState, item, displayContext, this.mc.field_1687, player, player.method_5628() + seed);
      itemState.method_65604(stack, queue, 15728880, class_4608.field_21444, 0);
   }

   void setupModelRenderState(CustomModels$ModelDefinition definition) {
   }

   void applyPrimitiveAnimation(
      class_4587 stack,
      CustomModels$Primitive primitive,
      CustomModels$Bounds bounds,
      float time,
      float walkPhase,
      float walkAmount,
      float attackSwing,
      boolean sneaking
   ) {
      float relativeX = primitive.centerX - bounds.centerX;
      float absX = Math.abs(relativeX);
      if (primitive.centerY < 0.46F) {
         float sidePhase = relativeX > 0.0F ? 0.0F : (float) Math.PI;
         float angle = class_3532.method_15362(walkPhase + sidePhase) * 20.0F * walkAmount;
         float sideSway = class_3532.method_15374(walkPhase + sidePhase) * 2.2F * walkAmount;
         if (sneaking) {
            angle *= 0.45F;
            sideSway *= 0.45F;
         }

         this.rotateAround(stack, primitive.centerX, primitive.maxY, primitive.centerZ, angle, CustomModels$Axis.X);
         this.rotateAround(stack, primitive.centerX, primitive.maxY, primitive.centerZ, sideSway, CustomModels$Axis.Z);
      } else if (primitive.centerY < 1.38F && absX > 0.34F) {
         boolean rightSide = relativeX > 0.0F;
         float sidePhase = rightSide ? (float) Math.PI : 0.0F;
         float angle = class_3532.method_15362(walkPhase + sidePhase) * 16.0F * walkAmount;
         angle += class_3532.method_15374(time * 1.8F + primitive.centerX) * 1.5F;
         if (attackSwing > 0.0F) {
            angle += rightSide ? 68.0F * attackSwing : -22.0F * attackSwing;
         }

         if (sneaking) {
            angle -= 3.0F;
         }

         float pivotX = rightSide ? primitive.minX : primitive.maxX;
         this.rotateAround(stack, pivotX, primitive.maxY - 0.04F, primitive.centerZ, angle, CustomModels$Axis.X);
         if (attackSwing > 0.0F && rightSide) {
            this.rotateAround(stack, pivotX, primitive.maxY - 0.04F, primitive.centerZ, 12.0F * attackSwing, CustomModels$Axis.Y);
         }
      } else if (primitive.centerY >= 1.38F) {
         float idle = class_3532.method_15374(time * 1.25F) * 1.0F;
         float hitNod = -4.0F * attackSwing;
         this.rotateAround(stack, primitive.centerX, primitive.minY + 0.05F, primitive.centerZ, idle + hitNod, CustomModels$Axis.X);
      }
   }

   void rotateAround(class_4587 stack, float pivotX, float pivotY, float pivotZ, float angle, CustomModels$Axis axis) {
      stack.method_46416(pivotX, pivotY, pivotZ);
      if (axis == CustomModels$Axis.X) {
         stack.method_22907(class_7833.field_40714.rotationDegrees(angle));
      }

      if (axis == CustomModels$Axis.Y) {
         stack.method_22907(class_7833.field_40716.rotationDegrees(angle));
      }

      if (axis == CustomModels$Axis.Z) {
         stack.method_22907(class_7833.field_40718.rotationDegrees(angle));
      }

      stack.method_46416(-pivotX, -pivotY, -pivotZ);
   }

   void drawPrimitive(class_4587 stack, CustomModels$Primitive primitive) {
      Matrix4f matrix = stack.method_23760().method_23761();
      if (primitive.textureId != null) {
         class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1575);

         for (int index : primitive.indices) {
            int positionIndex = index * 3;
            int uvIndex = index * 2;
            buffer.method_22918(matrix, primitive.positions[positionIndex], primitive.positions[positionIndex + 1], primitive.positions[positionIndex + 2])
               .method_22913(primitive.uvs[uvIndex], 1.0F - primitive.uvs[uvIndex + 1])
               .method_39415(primitive.color);
         }

         AuraRender.drawTextured(buffer, AuraRender.POS_TEX_COLOR_TRIS_SOLID, primitive.textureId);
      } else {
         class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);

         for (int index : primitive.indices) {
            int positionIndex = index * 3;
            buffer.method_22918(matrix, primitive.positions[positionIndex], primitive.positions[positionIndex + 1], primitive.positions[positionIndex + 2])
               .method_39415(primitive.color);
         }

         AuraRender.drawColor(buffer, AuraRender.POS_COLOR_TRIS_SOLID);
      }
   }

   CustomModels$ModelDefinition getDefinition() {
      return PATRICK;
   }

   List<CustomModels$Primitive> getModel(CustomModels$ModelDefinition definition) {
      return this.getPatrick();
   }

   List<CustomModels$Primitive> getUserModel(String name) {
      List<CustomModels$Primitive> cached = this.userModelCache.get(name);
      if (cached != null) {
         return cached;
      }

      if (this.userModelFailed.contains(name)) {
         return List.of();
      }

      Path path = this.userModelFiles.get(name);
      if (path == null) {
         this.userModelFailed.add(name);
         return List.of();
      }

      try {
         List<CustomModels$Primitive> primitives = this.loadUserModel(path, name);
         if (primitives.isEmpty()) {
            this.userModelFailed.add(name);
            return List.of();
         } else {
            this.userModelCache.put(name, primitives);
            this.userModelDefs.put(name, this.buildUserDefinition(name, primitives));
            return primitives;
         }
      } catch (Throwable t) {
         this.userModelFailed.add(name);
         return List.of();
      }
   }

   CustomModels$ModelDefinition buildUserDefinition(String name, List<CustomModels$Primitive> primitives) {
      float minY = Float.MAX_VALUE;
      float maxY = -Float.MAX_VALUE;
      float minX = Float.MAX_VALUE;
      float maxX = -Float.MAX_VALUE;
      float minZ = Float.MAX_VALUE;
      float maxZ = -Float.MAX_VALUE;

      for (CustomModels$Primitive p : primitives) {
         minY = Math.min(minY, p.minY);
         maxY = Math.max(maxY, p.maxY);
         minX = Math.min(minX, p.minX);
         maxX = Math.max(maxX, p.maxX);
         minZ = Math.min(minZ, p.minZ);
         maxZ = Math.max(maxZ, p.maxZ);
      }

      float h = Math.max(1.0E-4F, maxY - minY);
      float w = Math.max(1.0E-4F, maxX - minX);
      float d = Math.max(1.0E-4F, maxZ - minZ);
      float maxDim = Math.max(h, Math.max(w, d));
      float scale = class_3532.method_15363(1.6F / maxDim, 0.001F, 500.0F);
      float height = Math.max(0.3F, h * scale);
      float width = Math.max(0.3F, Math.max(w, d) * scale);
      return new CustomModels$ModelDefinition(name, null, null, scale, height, width);
   }

   List<CustomModels$Primitive> getPatrick() {
      if (this.patrick != null) {
         return this.patrick;
      }

      long now = System.currentTimeMillis();
      if (this.patrickLoadFailed && now - this.patrickLastLoadAttempt < 2000L) {
         return List.of();
      }

      this.patrickLastLoadAttempt = now;

      try {
         this.patrick = this.loadModel(PATRICK);
         this.patrickLoadFailed = this.patrick.isEmpty();
      } catch (Throwable ignored) {
         this.patrickLoadFailed = true;
         this.patrick = List.of();
      }

      return this.patrick;
   }

   List<CustomModels$Primitive> loadModel(CustomModels$ModelDefinition definition) throws Exception {
      Optional resource = this.mc.method_1478().method_14486(definition.modelId);
      if (resource.isEmpty()) {
         return List.of();
      }

      JsonObject root;
      try (InputStreamReader reader = new InputStreamReader(((class_3298)resource.get()).method_14482(), StandardCharsets.UTF_8)) {
         root = JsonParser.parseReader(reader).getAsJsonObject();
      }

      byte[] bytes = this.readBuffer(root, definition.modelId);
      ByteBuffer buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
      JsonArray bufferViews = root.getAsJsonArray("bufferViews");
      JsonArray accessors = root.getAsJsonArray("accessors");
      JsonArray meshes = root.getAsJsonArray("meshes");
      float[][] meshTransforms = this.readMeshTransforms(root, meshes.size());
      List materials = this.readMaterials(root, definition);
      ArrayList primitives = new ArrayList();

      for (int meshIndex = 0; meshIndex < meshes.size(); meshIndex++) {
         JsonArray meshPrimitives = meshes.get(meshIndex).getAsJsonObject().getAsJsonArray("primitives");

         for (int primitiveIndex = 0; primitiveIndex < meshPrimitives.size(); primitiveIndex++) {
            JsonObject primitive = meshPrimitives.get(primitiveIndex).getAsJsonObject();
            JsonObject attributes = primitive.getAsJsonObject("attributes");
            float[] positions = this.readFloats(buffer, bufferViews, accessors, attributes.get("POSITION").getAsInt(), 3);
            this.applyTransform(positions, meshTransforms[meshIndex]);
            float[] uvs = this.readFloats(buffer, bufferViews, accessors, attributes.get("TEXCOORD_0").getAsInt(), 2);
            int[] indices = this.readIndices(buffer, bufferViews, accessors, primitive.get("indices").getAsInt());
            CustomModels$MaterialInfo material = this.getMaterial(materials, primitive, definition);
            primitives.add(new CustomModels$Primitive(positions, uvs, indices, material.textureId, material.color));
         }
      }

      return primitives;
   }

   byte[] readBuffer(JsonObject root, class_2960 modelId) throws Exception {
      JsonArray buffers = root.getAsJsonArray("buffers");
      String uri = buffers.get(0).getAsJsonObject().get("uri").getAsString();
      int split = uri.indexOf(44);
      if (uri.startsWith("data:")) {
         return Base64.getDecoder().decode(split >= 0 ? uri.substring(split + 1) : uri);
      }

      String path = this.resolveResourcePath(modelId.method_12832(), uri);
      Optional resource = this.mc.method_1478().method_14486(class_2960.method_60655(modelId.method_12836(), path));
      if (resource.isEmpty()) {
         return new byte[0];
      }

      try (InputStream inputStream = ((class_3298)resource.get()).method_14482()) {
         return inputStream.readAllBytes();
      }
   }

   List<CustomModels$MaterialInfo> readMaterials(JsonObject root, CustomModels$ModelDefinition definition) {
      ArrayList<CustomModels$MaterialInfo> materials = new ArrayList<>();
      if (!root.has("materials")) {
         materials.add(new CustomModels$MaterialInfo(definition.textureId, -1));
         return materials;
      }

      JsonArray array = root.getAsJsonArray("materials");

      for (int i = 0; i < array.size(); i++) {
         JsonObject material = array.get(i).getAsJsonObject();
         class_2960 texture = this.readMaterialTexture(root, definition, material);
         int color = texture != null ? -1 : this.readMaterialColor(material);
         if (texture == null && definition.textureId != null) {
            texture = definition.textureId;
         }

         materials.add(new CustomModels$MaterialInfo(texture, color));
      }

      return materials;
   }

   CustomModels$MaterialInfo getMaterial(List<CustomModels$MaterialInfo> materials, JsonObject primitive, CustomModels$ModelDefinition definition) {
      int index;
      return primitive.has("material") && (index = primitive.get("material").getAsInt()) >= 0 && index < materials.size()
         ? materials.get(index)
         : new CustomModels$MaterialInfo(definition.textureId, -1);
   }

   class_2960 readMaterialTexture(JsonObject root, CustomModels$ModelDefinition definition, JsonObject material) {
      int textureIndex = -1;
      if (material.has("emissiveTexture")) {
         textureIndex = material.getAsJsonObject("emissiveTexture").get("index").getAsInt();
      } else {
         JsonObject pbr;
         if (material.has("pbrMetallicRoughness") && (pbr = material.getAsJsonObject("pbrMetallicRoughness")).has("baseColorTexture")) {
            textureIndex = pbr.getAsJsonObject("baseColorTexture").get("index").getAsInt();
         }
      }

      if (textureIndex >= 0 && root.has("textures") && root.has("images")) {
         JsonArray textures = root.getAsJsonArray("textures");
         if (textureIndex >= textures.size()) {
            return null;
         }

         JsonObject texture = textures.get(textureIndex).getAsJsonObject();
         if (!texture.has("source")) {
            return null;
         }

         int imageIndex = texture.get("source").getAsInt();
         JsonArray images = root.getAsJsonArray("images");
         if (imageIndex >= 0 && imageIndex < images.size()) {
            JsonObject image = images.get(imageIndex).getAsJsonObject();
            if (!image.has("uri")) {
               return null;
            }

            String uri = image.get("uri").getAsString();
            return uri.startsWith("data:")
               ? definition.textureId
               : class_2960.method_60655(definition.modelId.method_12836(), this.resolveResourcePath(definition.modelId.method_12832(), uri));
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   int readMaterialColor(JsonObject material) {
      if (material.has("emissiveFactor") && !material.has("emissiveTexture")) {
         JsonArray factor = material.getAsJsonArray("emissiveFactor");
         return this.argb(factor.get(0).getAsFloat(), factor.get(1).getAsFloat(), factor.get(2).getAsFloat(), 1.0F);
      } else {
         JsonObject pbr;
         if (material.has("pbrMetallicRoughness") && (pbr = material.getAsJsonObject("pbrMetallicRoughness")).has("baseColorFactor")) {
            JsonArray factor = pbr.getAsJsonArray("baseColorFactor");
            return this.argb(factor.get(0).getAsFloat(), factor.get(1).getAsFloat(), factor.get(2).getAsFloat(), factor.get(3).getAsFloat());
         } else {
            return -1;
         }
      }
   }

   int argb(float r, float g, float b, float a) {
      int ai = class_3532.method_15340((int)(a * 255.0F), 0, 255);
      int ri = class_3532.method_15340((int)(r * 255.0F), 0, 255);
      int gi = class_3532.method_15340((int)(g * 255.0F), 0, 255);
      int bi = class_3532.method_15340((int)(b * 255.0F), 0, 255);
      return ai << 24 | ri << 16 | gi << 8 | bi;
   }

   String resolveResourcePath(String modelPath, String uri) {
      String base = "";
      int slash = modelPath.lastIndexOf(47);
      if (slash >= 0) {
         base = modelPath.substring(0, slash + 1);
      }

      String[] parts = (base + uri).replace('\\', '/').split("/");
      ArrayDeque<String> clean = new ArrayDeque<>();

      for (String part : parts) {
         if (!part.isEmpty() && !".".equals(part)) {
            if ("..".equals(part)) {
               if (!clean.isEmpty()) {
                  clean.removeLast();
               }
            } else {
               clean.addLast(part);
            }
         }
      }

      return String.join("/", clean);
   }

   float[][] readMeshTransforms(JsonObject root, int meshCount) {
      float[][] transforms = new float[meshCount][16];

      for (int i = 0; i < meshCount; i++) {
         transforms[i] = this.identityMatrix();
      }

      if (!root.has("nodes")) {
         return transforms;
      }

      JsonArray nodes = root.getAsJsonArray("nodes");
      boolean[] visited = new boolean[nodes.size()];
      if (root.has("scenes")) {
         int sceneIndex = this.getInt(root, "scene", 0);
         JsonObject scene = root.getAsJsonArray("scenes").get(sceneIndex).getAsJsonObject();
         if (scene.has("nodes")) {
            JsonArray roots = scene.getAsJsonArray("nodes");

            for (int i = 0; i < roots.size(); i++) {
               this.visitNode(nodes, roots.get(i).getAsInt(), this.identityMatrix(), transforms, visited);
            }
         }
      }

      for (int i = 0; i < nodes.size(); i++) {
         if (!visited[i]) {
            this.visitNode(nodes, i, this.identityMatrix(), transforms, visited);
         }
      }

      return transforms;
   }

   void visitNode(JsonArray nodes, int nodeIndex, float[] parent, float[][] transforms, boolean[] visited) {
      if (nodeIndex >= 0 && nodeIndex < nodes.size()) {
         visited[nodeIndex] = true;
         JsonObject node = nodes.get(nodeIndex).getAsJsonObject();
         float[] local = this.readNodeMatrix(node);
         float[] combined = this.multiply(parent, local);
         int meshIndex;
         if (node.has("mesh") && (meshIndex = node.get("mesh").getAsInt()) >= 0 && meshIndex < transforms.length) {
            transforms[meshIndex] = combined;
         }

         if (node.has("children")) {
            JsonArray children = node.getAsJsonArray("children");

            for (int i = 0; i < children.size(); i++) {
               this.visitNode(nodes, children.get(i).getAsInt(), combined, transforms, visited);
            }
         }
      }
   }

   float[] readNodeMatrix(JsonObject node) {
      if (!node.has("matrix")) {
         float[] matrix = this.identityMatrix();
         if (node.has("rotation")) {
            JsonArray rotation = node.getAsJsonArray("rotation");
            matrix = this.quaternionMatrix(
               rotation.get(0).getAsFloat(), rotation.get(1).getAsFloat(), rotation.get(2).getAsFloat(), rotation.get(3).getAsFloat()
            );
         }

         if (node.has("translation")) {
            JsonArray translation = node.getAsJsonArray("translation");
            matrix[12] = translation.get(0).getAsFloat();
            matrix[13] = translation.get(1).getAsFloat();
            matrix[14] = translation.get(2).getAsFloat();
         }

         if (node.has("scale")) {
            JsonArray scale = node.getAsJsonArray("scale");
            matrix[0] *= scale.get(0).getAsFloat();
            matrix[5] *= scale.get(1).getAsFloat();
            matrix[10] *= scale.get(2).getAsFloat();
         }

         return matrix;
      } else {
         JsonArray matrix = node.getAsJsonArray("matrix");
         float[] values = new float[16];

         for (int i = 0; i < 16; i++) {
            values[i] = matrix.get(i).getAsFloat();
         }

         return values;
      }
   }

   float[] identityMatrix() {
      float[] matrix = new float[16];
      matrix[0] = 1.0F;
      matrix[5] = 1.0F;
      matrix[10] = 1.0F;
      matrix[15] = 1.0F;
      return matrix;
   }

   float[] quaternionMatrix(float x, float y, float z, float w) {
      float[] matrix = this.identityMatrix();
      float xx = x * x;
      float yy = y * y;
      float zz = z * z;
      float xy = x * y;
      float xz = x * z;
      float yz = y * z;
      float wx = w * x;
      float wy = w * y;
      float wz = w * z;
      matrix[0] = 1.0F - 2.0F * (yy + zz);
      matrix[1] = 2.0F * (xy + wz);
      matrix[2] = 2.0F * (xz - wy);
      matrix[4] = 2.0F * (xy - wz);
      matrix[5] = 1.0F - 2.0F * (xx + zz);
      matrix[6] = 2.0F * (yz + wx);
      matrix[8] = 2.0F * (xz + wy);
      matrix[9] = 2.0F * (yz - wx);
      matrix[10] = 1.0F - 2.0F * (xx + yy);
      return matrix;
   }

   float[] multiply(float[] a, float[] b) {
      float[] result = new float[16];

      for (int col = 0; col < 4; col++) {
         for (int row = 0; row < 4; row++) {
            result[col * 4 + row] = a[0 + row] * b[col * 4 + 0] + a[4 + row] * b[col * 4 + 1] + a[8 + row] * b[col * 4 + 2] + a[12 + row] * b[col * 4 + 3];
         }
      }

      return result;
   }

   void applyTransform(float[] positions, float[] matrix) {
      for (int i = 0; i < positions.length; i += 3) {
         float x = positions[i];
         float y = positions[i + 1];
         float z = positions[i + 2];
         positions[i] = matrix[0] * x + matrix[4] * y + matrix[8] * z + matrix[12];
         positions[i + 1] = matrix[1] * x + matrix[5] * y + matrix[9] * z + matrix[13];
         positions[i + 2] = matrix[2] * x + matrix[6] * y + matrix[10] * z + matrix[14];
      }
   }

   float[] readFloats(ByteBuffer buffer, JsonArray bufferViews, JsonArray accessors, int accessorIndex, int components) {
      JsonObject accessor = accessors.get(accessorIndex).getAsJsonObject();
      JsonObject view = bufferViews.get(accessor.get("bufferView").getAsInt()).getAsJsonObject();
      int count = accessor.get("count").getAsInt();
      int base = this.getInt(view, "byteOffset", 0) + this.getInt(accessor, "byteOffset", 0);
      int stride = this.getInt(view, "byteStride", components * 4);
      float[] values = new float[count * components];

      for (int i = 0; i < count; i++) {
         int offset = base + i * stride;

         for (int component = 0; component < components; component++) {
            values[i * components + component] = buffer.getFloat(offset + component * 4);
         }
      }

      return values;
   }

   int[] readIndices(ByteBuffer buffer, JsonArray bufferViews, JsonArray accessors, int accessorIndex) {
      JsonObject accessor = accessors.get(accessorIndex).getAsJsonObject();
      JsonObject view = bufferViews.get(accessor.get("bufferView").getAsInt()).getAsJsonObject();
      int count = accessor.get("count").getAsInt();
      int componentType = accessor.get("componentType").getAsInt();
      int componentSize = componentType == 5125 ? 4 : (componentType == 5123 ? 2 : 1);
      int base = this.getInt(view, "byteOffset", 0) + this.getInt(accessor, "byteOffset", 0);
      int stride = this.getInt(view, "byteStride", componentSize);
      int[] values = new int[count];

      for (int i = 0; i < count; i++) {
         int offset = base + i * stride;
         values[i] = componentType == 5125
            ? buffer.getInt(offset)
            : (componentType == 5123 ? Short.toUnsignedInt(buffer.getShort(offset)) : Byte.toUnsignedInt(buffer.get(offset)));
      }

      return values;
   }

   int getInt(JsonObject object, String key, int defaultValue) {
      return object.has(key) ? object.get(key).getAsInt() : defaultValue;
   }

   List<CustomModels$Primitive> loadUserModel(Path path, String name) throws Exception {
      String fileName = path.getFileName().toString().toLowerCase(Locale.ROOT);
      return !fileName.endsWith(".glb") && !fileName.endsWith(".vrm") ? this.loadGltfDisk(path, name) : this.loadGlb(path, name);
   }

   List<CustomModels$Primitive> loadGltfDisk(Path path, String name) throws Exception {
      InputStreamReader reader = new InputStreamReader(Files.newInputStream(path), StandardCharsets.UTF_8);

      JsonObject root;
      try {
         root = JsonParser.parseReader(reader).getAsJsonObject();
      } catch (Throwable var26) {
         try {
            reader.close();
         } catch (Throwable var25) {
            var26.addSuppressed(var25);
         }

         throw var26;
      }

      reader.close();
      Path var27 = path.getParent();
      JsonArray buffersArr = root.getAsJsonArray("buffers");
      if (buffersArr != null && buffersArr.size() != 0) {
         String uri = buffersArr.get(0).getAsJsonObject().get("uri").getAsString();
         byte[] bin = this.readDiskBuffer(var27, uri);
         ByteBuffer buffer = ByteBuffer.wrap(bin).order(ByteOrder.LITTLE_ENDIAN);
         JsonArray bufferViews = root.getAsJsonArray("bufferViews");
         JsonArray accessors = root.getAsJsonArray("accessors");
         JsonArray meshes = root.getAsJsonArray("meshes");
         if (meshes == null) {
            return List.of();
         }

         float[][] meshTransforms = this.readMeshTransforms(root, meshes.size());
         List<CustomModels$MaterialInfo> materials = this.readMaterialsDisk(root, var27, name);
         CustomModels$ModelDefinition fallback = new CustomModels$ModelDefinition(name, null, null, 1.0F, 1.79F, 1.0F);
         ArrayList<CustomModels$Primitive> primitives = new ArrayList<>();

         for (int meshIndex = 0; meshIndex < meshes.size(); meshIndex++) {
            JsonArray meshPrimitives = meshes.get(meshIndex).getAsJsonObject().getAsJsonArray("primitives");
            if (meshPrimitives != null) {
               for (int primitiveIndex = 0; primitiveIndex < meshPrimitives.size(); primitiveIndex++) {
                  JsonObject primitive = meshPrimitives.get(primitiveIndex).getAsJsonObject();
                  JsonObject attributes = primitive.getAsJsonObject("attributes");
                  if (attributes != null && attributes.has("POSITION") && primitive.has("indices")) {
                     float[] positions = this.readFloats(buffer, bufferViews, accessors, attributes.get("POSITION").getAsInt(), 3);
                     this.applyTransform(positions, meshTransforms[meshIndex]);
                     float[] uvs = attributes.has("TEXCOORD_0")
                        ? this.readFloats(buffer, bufferViews, accessors, attributes.get("TEXCOORD_0").getAsInt(), 2)
                        : new float[positions.length / 3 * 2];
                     int[] indices = this.readIndices(buffer, bufferViews, accessors, primitive.get("indices").getAsInt());
                     CustomModels$MaterialInfo material = this.getMaterial(materials, primitive, fallback);
                     primitives.add(new CustomModels$Primitive(positions, uvs, indices, material.textureId, material.color));
                  }
               }
            }
         }

         return primitives;
      } else {
         return List.of();
      }
   }

   byte[] readDiskBuffer(Path dir, String uri) throws Exception {
      if (uri.startsWith("data:")) {
         int split = uri.indexOf(44);
         return Base64.getDecoder().decode(split >= 0 ? uri.substring(split + 1) : uri);
      } else {
         String decoded = URLDecoder.decode(uri, StandardCharsets.UTF_8);
         return Files.readAllBytes(dir.resolve(decoded));
      }
   }

   List<CustomModels$MaterialInfo> readMaterialsDisk(JsonObject root, Path dir, String name) {
      ArrayList<CustomModels$MaterialInfo> materials = new ArrayList<>();
      if (!root.has("materials")) {
         materials.add(new CustomModels$MaterialInfo(null, -1));
         return materials;
      }

      JsonArray array = root.getAsJsonArray("materials");

      for (int i = 0; i < array.size(); i++) {
         JsonObject material = array.get(i).getAsJsonObject();
         class_2960 texture = this.readMaterialTextureDisk(root, dir, material, name);
         int color = texture != null ? -1 : this.readMaterialColor(material);
         materials.add(new CustomModels$MaterialInfo(texture, color));
      }

      return materials;
   }

   class_2960 readMaterialTextureDisk(JsonObject root, Path dir, JsonObject material, String name) {
      int textureIndex = -1;
      JsonObject pbr;
      if (material.has("pbrMetallicRoughness") && (pbr = material.getAsJsonObject("pbrMetallicRoughness")).has("baseColorTexture")) {
         textureIndex = pbr.getAsJsonObject("baseColorTexture").get("index").getAsInt();
      }

      if (textureIndex < 0 && material.has("emissiveTexture")) {
         textureIndex = material.getAsJsonObject("emissiveTexture").get("index").getAsInt();
      }

      if (textureIndex >= 0 && root.has("textures") && root.has("images")) {
         JsonArray textures = root.getAsJsonArray("textures");
         if (textureIndex >= textures.size()) {
            return null;
         }

         JsonObject texture = textures.get(textureIndex).getAsJsonObject();
         if (!texture.has("source")) {
            return null;
         }

         int imageIndex = texture.get("source").getAsInt();
         JsonArray images = root.getAsJsonArray("images");
         if (imageIndex >= 0 && imageIndex < images.size()) {
            JsonObject image = images.get(imageIndex).getAsJsonObject();
            if (!image.has("uri")) {
               return null;
            }

            try {
               byte[] imageBytes = this.readDiskBuffer(dir, image.get("uri").getAsString());
               return this.registerImageTexture(imageBytes, name, imageIndex);
            } catch (Throwable t) {
               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   List<CustomModels$Primitive> loadGlb(Path path, String name) throws Exception {
      byte[] bytes = Files.readAllBytes(path);
      if (bytes.length < 12) {
         return List.of();
      }

      ByteBuffer head = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
      int magic = head.getInt();
      if (magic != 1179937895) {
         return List.of();
      }

      head.getInt();
      head.getInt();
      JsonObject root = null;
      byte[] bin = null;
      int pos = 12;

      while (pos + 8 <= bytes.length) {
         ByteBuffer ch = ByteBuffer.wrap(bytes, pos, 8).order(ByteOrder.LITTLE_ENDIAN);
         int chunkLength = ch.getInt();
         int chunkType = ch.getInt();
         if (chunkLength < 0) {
            break;
         }

         pos += 8;
         if (pos + chunkLength > bytes.length) {
            break;
         }

         if (chunkType == 1313821514) {
            root = JsonParser.parseString(new String(bytes, pos, chunkLength, StandardCharsets.UTF_8)).getAsJsonObject();
         } else if (chunkType == 5130562) {
            bin = Arrays.copyOfRange(bytes, pos, pos + chunkLength);
         }

         pos += chunkLength;
      }

      if (root != null && bin != null) {
         ByteBuffer buffer = ByteBuffer.wrap(bin).order(ByteOrder.LITTLE_ENDIAN);
         JsonArray bufferViews = root.getAsJsonArray("bufferViews");
         JsonArray accessors = root.getAsJsonArray("accessors");
         JsonArray meshes = root.getAsJsonArray("meshes");
         if (meshes == null) {
            return List.of();
         }

         float[][] meshTransforms = this.readMeshTransforms(root, meshes.size());
         List<CustomModels$MaterialInfo> materials = this.readMaterialsGlb(root, bin, bufferViews, name);
         CustomModels$ModelDefinition fallback = new CustomModels$ModelDefinition(name, null, null, 1.0F, 1.79F, 1.0F);
         ArrayList<CustomModels$Primitive> primitives = new ArrayList<>();

         for (int meshIndex = 0; meshIndex < meshes.size(); meshIndex++) {
            JsonArray meshPrimitives = meshes.get(meshIndex).getAsJsonObject().getAsJsonArray("primitives");
            if (meshPrimitives != null) {
               for (int primitiveIndex = 0; primitiveIndex < meshPrimitives.size(); primitiveIndex++) {
                  JsonObject primitive = meshPrimitives.get(primitiveIndex).getAsJsonObject();
                  JsonObject attributes = primitive.getAsJsonObject("attributes");
                  if (attributes != null && attributes.has("POSITION") && primitive.has("indices")) {
                     float[] positions = this.readFloats(buffer, bufferViews, accessors, attributes.get("POSITION").getAsInt(), 3);
                     this.applyTransform(positions, meshTransforms[meshIndex]);
                     float[] uvs = attributes.has("TEXCOORD_0")
                        ? this.readFloats(buffer, bufferViews, accessors, attributes.get("TEXCOORD_0").getAsInt(), 2)
                        : new float[positions.length / 3 * 2];
                     int[] indices = this.readIndices(buffer, bufferViews, accessors, primitive.get("indices").getAsInt());
                     CustomModels$MaterialInfo material = this.getMaterial(materials, primitive, fallback);
                     primitives.add(new CustomModels$Primitive(positions, uvs, indices, material.textureId, material.color));
                  }
               }
            }
         }

         return primitives;
      } else {
         return List.of();
      }
   }

   List<CustomModels$MaterialInfo> readMaterialsGlb(JsonObject root, byte[] bin, JsonArray bufferViews, String name) {
      ArrayList<CustomModels$MaterialInfo> materials = new ArrayList<>();
      if (!root.has("materials")) {
         materials.add(new CustomModels$MaterialInfo(null, -1));
         return materials;
      }

      JsonArray array = root.getAsJsonArray("materials");

      for (int i = 0; i < array.size(); i++) {
         JsonObject material = array.get(i).getAsJsonObject();
         class_2960 texture = this.readMaterialTextureGlb(root, bin, bufferViews, material, name);
         int color = texture != null ? -1 : this.readMaterialColor(material);
         materials.add(new CustomModels$MaterialInfo(texture, color));
      }

      return materials;
   }

   class_2960 readMaterialTextureGlb(JsonObject root, byte[] bin, JsonArray bufferViews, JsonObject material, String name) {
      int textureIndex = -1;
      JsonObject pbr;
      if (material.has("pbrMetallicRoughness") && (pbr = material.getAsJsonObject("pbrMetallicRoughness")).has("baseColorTexture")) {
         textureIndex = pbr.getAsJsonObject("baseColorTexture").get("index").getAsInt();
      }

      if (textureIndex < 0 && material.has("emissiveTexture")) {
         textureIndex = material.getAsJsonObject("emissiveTexture").get("index").getAsInt();
      }

      if (textureIndex >= 0 && root.has("textures") && root.has("images")) {
         JsonArray textures = root.getAsJsonArray("textures");
         if (textureIndex >= textures.size()) {
            return null;
         }

         JsonObject texture = textures.get(textureIndex).getAsJsonObject();
         if (!texture.has("source")) {
            return null;
         }

         int imageIndex = texture.get("source").getAsInt();
         JsonArray images = root.getAsJsonArray("images");
         if (imageIndex >= 0 && imageIndex < images.size()) {
            JsonObject image = images.get(imageIndex).getAsJsonObject();

            try {
               byte[] imageBytes = null;
               if (image.has("bufferView")) {
                  JsonObject view = bufferViews.get(image.get("bufferView").getAsInt()).getAsJsonObject();
                  int offset = this.getInt(view, "byteOffset", 0);
                  int length = view.get("byteLength").getAsInt();
                  imageBytes = Arrays.copyOfRange(bin, offset, offset + length);
               } else {
                  String uri;
                  if (image.has("uri") && (uri = image.get("uri").getAsString()).startsWith("data:")) {
                     int split = uri.indexOf(44);
                     imageBytes = Base64.getDecoder().decode(split >= 0 ? uri.substring(split + 1) : uri);
                  }
               }

               return imageBytes == null ? null : this.registerImageTexture(imageBytes, name, imageIndex);
            } catch (Throwable t) {
               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   class_2960 registerImageTexture(byte[] bytes, String name, int imageIndex) throws Exception {
      String key = sanitize(name) + "_" + imageIndex;
      class_2960 id = class_2960.method_60655("snowvisuals", "usermodel/" + key);
      if (this.registeredTextures.contains(key)) {
         return id;
      }

      class_1011 image = class_1011.method_49277(bytes);
      this.mc.method_1531().method_4616(id, new class_1043(() -> "snowvisuals/usermodel/" + key, image));
      this.registeredTextures.add(key);
      return id;
   }

   static String sanitize(String input) {
      StringBuilder sb = new StringBuilder();

      for (char c : input.toLowerCase(Locale.ROOT).toCharArray()) {
         if ((c < 'a' || c > 'z') && (c < '0' || c > '9') && c != '_' && c != '-' && c != '.') {
            sb.append('_');
         } else {
            sb.append(c);
         }
      }

      return sb.length() == 0 ? "model" : sb.toString();
   }

   void scanUserModels() {
      this.userModelFiles.clear();

      try {
         Files.createDirectories(MODELS_DIR);

         try (Stream<Path> stream = Files.list(MODELS_DIR)) {
            stream.filter(p -> {
               String n = p.getFileName().toString().toLowerCase(Locale.ROOT);
               return n.endsWith(".glb") || n.endsWith(".gltf") || n.endsWith(".vrm");
            }).sorted().forEach(p -> {
               String fileName = p.getFileName().toString();
               int dot = fileName.lastIndexOf(46);
               String displayName = dot > 0 ? fileName.substring(0, dot) : fileName;
               this.userModelFiles.put(displayName, p);
            });
         }
      } catch (Throwable var6) {
      }

      ArrayList<String> modes = new ArrayList<>();
      modes.add("Патрик");
      modes.addAll(this.userModelFiles.keySet());
      this.model.setModes(modes);
   }

   void refreshUserModels() {
      this.userModelCache.clear();
      this.userModelDefs.clear();
      this.userModelFailed.clear();
      this.scanUserModels();
   }

   void openAddModel() {
      try {
         Files.createDirectories(MODELS_DIR);
         Path readme = MODELS_DIR.resolve("КАК_ДОБАВИТЬ_МОДЕЛЬ.txt");
         this.writeInstructions(readme);
         class_156.method_668().method_670("https://hub.vroid.com/en/");
         class_156.method_668().method_60932(MODELS_DIR);
         class_156.method_668().method_60932(readme);
      } catch (Throwable var2) {
      }
   }

   void writeInstructions(Path path) {
      try {
         String text = String.join(
            "\r\n",
            "=== Как добавить свою модель в SnowVisuals ===",
            "",
            "1) Скачай модель-персонажа (аниме-аватары, бесплатные есть):",
            "   https://hub.vroid.com/en/",
            "   (VRoid Hub: выбери аватар -> Download -> файл .vrm.",
            "    Свою девушку можно слепить в VRoid Studio и экспортнуть .vrm.",
            "    Поддерживаются .vrm, .glb (один файл) и .gltf (+ .bin/текстуры).)",
            "2) Положи файл(ы) модели в ЭТУ папку:",
            "   " + MODELS_DIR,
            "3) В игре открой ClickGUI -> CustomModels -> нажми \"Обновить список моделей\".",
            "4) Выбери свою модель в настройке \"Модель\" и включи \"На себя\".",
            "",
            "Подсказки:",
            "- Имя модели в списке = имя файла без .glb",
            "- Лучше всего работают humanoid-модели (руки/ноги анимируются сами).",
            "- Размер подгоняется автоматически под рост игрока.",
            ""
         );
         Files.writeString(path, text, StandardCharsets.UTF_8);
      } catch (Throwable var3) {
      }
   }

   public static boolean shouldReplaceState(class_10042 state) {
      if (!(state instanceof class_10055)) {
         return false;
      }

      CustomModels customModels = getActive();
      if (customModels == null) {
         return false;
      }

      class_310 client = class_310.method_1551();
      RenderStateExtension extension;
      return client.field_1755 instanceof class_490
         ? false
         : state instanceof RenderStateExtension && (extension = (RenderStateExtension)state).SnowVisuals$isLocalPlayer();
   }

   public static boolean isReplacing(class_1657 player) {
      CustomModels customModels = getActive();
      if (customModels != null && player != null) {
         class_310 client = class_310.method_1551();
         return player == client.field_1724;
      } else {
         return false;
      }
   }

   public static float getVisualScale(class_1657 player) {
      CustomModels customModels = getActive();
      return customModels != null && player != null ? customModels.getDefinition().scale : 1.0F;
   }

   public static float getVisualHeight(class_1657 player) {
      CustomModels customModels = getActive();
      return customModels != null && player != null && isReplacing(player)
         ? (player.method_5715() ? customModels.getDefinition().height * 0.88F : customModels.getDefinition().height)
         : 1.8F;
   }

   public static float getVisualWidth(class_1657 player) {
      CustomModels customModels = getActive();
      return customModels != null && player != null && isReplacing(player) ? customModels.getDefinition().width : 0.6F;
   }

   public static boolean shouldUsePatrickFirstPersonHands() {
      CustomModels customModels = getActive();
      if (customModels != null && customModels.model.is("Патрик")) {
         class_310 client = class_310.method_1551();
         return client.field_1724 != null && client.field_1690 != null && client.field_1690.method_31044().method_31034();
      } else {
         return false;
      }
   }

   static CustomModels getActive() {
      if (ModuleManager.INSTANCE == null) {
         return null;
      }

      CustomModels customModels = ModuleManager.INSTANCE.getModule(CustomModels.class);
      return customModels != null && customModels.isEnabled() ? customModels : null;
   }

   CustomModels$Bounds getBounds(List<CustomModels$Primitive> primitives) {
      float minX = Float.MAX_VALUE;
      float minY = Float.MAX_VALUE;
      float minZ = Float.MAX_VALUE;
      float maxX = -Float.MAX_VALUE;
      float maxZ = -Float.MAX_VALUE;

      for (CustomModels$Primitive primitive : primitives) {
         minX = Math.min(minX, primitive.minX);
         minY = Math.min(minY, primitive.minY);
         minZ = Math.min(minZ, primitive.minZ);
         maxX = Math.max(maxX, primitive.maxX);
         maxZ = Math.max(maxZ, primitive.maxZ);
      }

      return new CustomModels$Bounds((minX + maxX) * 0.5F, minY, (minZ + maxZ) * 0.5F);
   }
}
