<template>
  <div class="human-chart">
    <h2>人体健康指标分布</h2>
    <div ref="humanContainer" class="human-container"></div>
    <div class="health-indicators">
      <h3>健康指标</h3>
      <ul>
        <li v-for="(indicator, index) in healthIndicators" :key="index" :style="{ color: getColorByHealthValue(indicator.value) }">
          {{ indicator.name }}: {{ indicator.value }}%
        </li>
      </ul>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import * as THREE from 'three';
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js';
import { GLTFLoader } from 'three/examples/jsm/loaders/GLTFLoader.js';

const humanContainer = ref(null);

const healthIndicators = [
  { name: '血压', value: 85, position: new THREE.Vector3(0, 1.5, 0) },
  { name: '心率', value: 75, position: new THREE.Vector3(0, 0.5, 0) },
  { name: '血糖', value: 65, position: new THREE.Vector3(0, -0.5, 0) },
  { name: '血氧', value: 80, position: new THREE.Vector3(0, -1.5, 0) },
  { name: '肌肉质量', value: 70, position: new THREE.Vector3(0, -2.5, 0) },
];

function getColorByHealthValue(value) {
  if (value >= 80) return '#4CAF50'; // 健康 - 绿色
  if (value >= 60) return '#FFC107'; // 中等 - 黄色
  return '#F44336'; // 危险 - 红色
}

onMounted(() => {
  // 场景设置
  const scene = new THREE.Scene();
  scene.background = new THREE.Color(0xf0f0f0);

  // 相机设置
  const camera = new THREE.PerspectiveCamera(75, 400 / 500, 0.1, 1000);
  camera.position.set(0, 1, 5);

  // 渲染器设置
  const renderer = new THREE.WebGLRenderer({ antialias: true });
  renderer.setSize(400, 500);
  humanContainer.value.appendChild(renderer.domElement);

  // 添加轨道控制
  const controls = new OrbitControls(camera, renderer.domElement);
  controls.enableDamping = true;
  controls.dampingFactor = 0.05;

  // 加载3D人体模型
  const loader = new GLTFLoader();
  loader.load('path/to/your/human-model.glb', (gltf) => {
    const humanModel = gltf.scene;
    scene.add(humanModel);

    // 设置人体各部位颜色
    healthIndicators.forEach(indicator => {
      const color = getColorByHealthValue(indicator.value);
      // 假设人体模型各部位有特定名称，根据实际模型结构调整
      const part = humanModel.getObjectByName(`part-${indicator.name}`);
      if (part && part.material) {
        part.material.color.set(color);
      }
    });

    // 添加标签
    healthIndicators.forEach(indicator => {
      const labelDiv = document.createElement('div');
      labelDiv.className = 'health-label';
      labelDiv.innerHTML = `${indicator.name}: ${indicator.value}%`;
      labelDiv.style.color = getColorByHealthValue(indicator.value);
      labelDiv.style.position = 'absolute';
      labelDiv.style.pointerEvents = 'none';
      humanContainer.value.appendChild(labelDiv);

      const labelPosition = new THREE.Vector3().copy(indicator.position);
      const labelSize = {
        width: 100,
        height: 20
      };
      const labelScreenPosition = labelPosition.clone();
      labelScreenPosition.project(camera);

      labelDiv.style.left = `${(labelScreenPosition.x * 0.5 + 0.5) * 400 - labelSize.width / 2}px`;
      labelDiv.style.top = `${(labelScreenPosition.y * -0.5 + 0.5) * 500 - labelSize.height / 2}px`;
      labelDiv.style.transform = `scale(${1 / camera.position.z})`;
    });

  }, undefined, (error) => {
    console.error('加载模型出错:', error);
  });

  // 添加光源
  const ambientLight = new THREE.AmbientLight(0x404040);
  scene.add(ambientLight);

  const directionalLight = new THREE.DirectionalLight(0xffffff, 0.8);
  directionalLight.position.set(1, 1, 1);
  scene.add(directionalLight);

  // 动画循环
  const animate = () => {
    requestAnimationFrame(animate);
    controls.update();
    renderer.render(scene, camera);
  };
  animate();

  // 窗口大小调整
  window.addEventListener('resize', () => {
    camera.aspect = 400 / 500;
    camera.updateProjectionMatrix();
    renderer.setSize(400, 500);
  });
});
</script>

<style scoped>
.human-chart {
  width: 48%;
  display: inline-block;
  vertical-align: top;
  margin: 20px;
  text-align: center;
}

.health-indicators {
  width: 100%;
  margin-top: 20px;
  padding: 10px;
  background-color: #f5f5f5;
  border-radius: 5px;
}

.health-indicators h3 {
  margin-top: 0;
}

.health-indicators ul {
  list-style-type: none;
  padding: 0;
}

.health-indicators li {
  padding: 5px 0;
}
</style>