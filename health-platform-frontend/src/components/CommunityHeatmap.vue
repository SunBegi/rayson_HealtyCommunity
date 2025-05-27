<template>
  <div class="heatmap-chart">
    <h2>社区健康水平热力图</h2>
    <div ref="heatmapContainer" class="heatmap-container"></div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import * as d3 from 'd3';

const heatmapContainer = ref(null);
const tooltip = ref(null);

onMounted(() => {
  const width = 400;
  const height = 400;
  const margin = { top: 20, right: 20, bottom: 40, left: 40 };

  // 示例数据
  const communityData = [
    { x: 0, y: 0, value: 0.85 },
    { x: 0, y: 1, value: 0.75 },
    { x: 0, y: 2, value: 0.65 },
    { x: 1, y: 0, value: 0.92 },
    { x: 1, y: 1, value: 0.88 },
    { x: 1, y: 2, value: 0.75 },
    { x: 2, y: 0, value: 0.76 },
    { x: 2, y: 1, value: 0.68 },
    { x: 2, y: 2, value: 0.81 }
  ];

  // 创建 SVG
  const svg = d3.select(heatmapContainer.value)
      .append("svg")
      .attr("width", width)
      .attr("height", height)
      .append("g")
      .attr("transform", `translate(${margin.left},${margin.top})`);

  // 创建颜色比例尺
  const colorScale = d3.scaleSequential()
      .interpolator(d3.interpolateYlOrRd)
      .domain([0.5, 1]);

  // 创建 X 和 Y 比例尺
  const x = d3.scaleBand()
      .domain([0, 1, 2])
      .range([0, width - margin.left - margin.right])
      .padding(0.01);

  const y = d3.scaleBand()
      .domain([0, 1, 2])
      .range([0, height - margin.top - margin.bottom])
      .padding(0.01);

  // 创建热力图方块
  svg.selectAll("rect")
      .data(communityData)
      .enter()
      .append("rect")
      .attr("x", d => x(d.x))
      .attr("y", d => y(d.y))
      .attr("width", x.bandwidth())
      .attr("height", y.bandwidth())
      .style("fill", d => colorScale(d.value))
      .on("mouseover", (event, d) => {
        tooltip.value
            .style("opacity", 1)
            .html(`社区 [${d.x},${d.y}]<br>健康指数: ${d.value.toFixed(2)}`)
            .style("left", (event.pageX + 10) + "px")
            .style("top", (event.pageY - 28) + "px");
      })
      .on("mouseout", () => {
        tooltip.value.style("opacity", 0);
      });

  // 添加 X 轴
  svg.append("g")
      .attr("transform", `translate(0,${height - margin.top - margin.bottom})`)
      .call(d3.axisBottom(x).tickFormat(d => `区 ${d + 1}`))
      .selectAll("text")
      .style("text-anchor", "end")
      .attr("dx", "-.8em")
      .attr("dy", ".15em")
      .attr("transform", "rotate(-45)");

  // 添加 Y 轴
  svg.append("g")
      .call(d3.axisLeft(y).tickFormat(d => `区 ${d + 1}`));

  // 添加颜色图例
  const legend = svg.append("g")
      .attr("transform", `translate(${width - margin.left - 60}, ${height - margin.top - 30})`);

  const legendScale = d3.scaleLinear()
      .domain([0.5, 1])
      .range([0, 100]);

  const legendAxis = d3.axisRight(legendScale)
      .tickSize(6)
      .ticks(3);

  legend.append("g")
      .attr("transform", "translate(0,0)")
      .call(legendAxis);

  legend.append("defs")
      .append("linearGradient")
      .attr("id", "gradient")
      .attr("x1", "0%")
      .attr("y1", "0%")
      .attr("x2", "0%")
      .attr("y2", "100%")
      .selectAll("stop")
      .data([
        { offset: "0%", color: colorScale(1) },
        { offset: "50%", color: colorScale(0.75) },
        { offset: "100%", color: colorScale(0.5) }
      ])
      .enter()
      .append("stop")
      .attr("offset", d => d.offset)
      .attr("stop-color", d => d.color);

  legend.append("rect")
      .attr("width", 10)
      .attr("height", 100)
      .style("fill", "url(#gradient)");

  // 创建工具提示
  tooltip.value = d3.select("body").append("div")
      .attr("class", "tooltip")
      .style("position", "absolute")
      .style("padding", "10px")
      .style("background", "white")
      .style("border", "1px solid #ddd")
      .style("border-radius", "4px")
      .style("pointer-events", "none")
      .style("opacity", 0);
});
</script>

<style scoped>
.heatmap-chart {
  width: 48%;
  display: inline-block;
  vertical-align: top;
  margin: 20px;
}
</style>