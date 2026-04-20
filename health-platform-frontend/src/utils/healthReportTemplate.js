// 健康报告HTML模板
export const createHealthReportHtml = (data) => {
  const {
    overallScore,
    healthLevelText,
    healthLevelDescription,
    profile,
    current,
    stepGoal,
    sleepGoal,
    waterGoal,
    exerciseGoal,
    currentSteps,
    currentSleep,
    currentWater,
    currentExerciseDuration,
    today,
    nutritionScore,
    exerciseScore,
    sleepScore,
    lifestyleScore,
    recommendationsHtml
  } = data

  const stepGoalNum = Number(stepGoal) || 8000
  const sleepGoalNum = Number(sleepGoal) || 8
  const waterGoalNum = Number(waterGoal) || 2000
  const exerciseGoalNum = Number(exerciseGoal) || 30
  const stepPct = stepGoalNum > 0 ? Math.min(100, Math.round((Number(currentSteps) || 0) / stepGoalNum * 100)) : 0
  const sleepPct = sleepGoalNum > 0 ? Math.min(100, Math.round((Number(currentSleep) || 0) / sleepGoalNum * 100)) : 0
  const waterPct = waterGoalNum > 0 ? Math.min(100, Math.round((Number(currentWater) || 0) / waterGoalNum * 100)) : 0
  const exercisePct = exerciseGoalNum > 0 ? Math.min(100, Math.round((Number(currentExerciseDuration) || 0) / exerciseGoalNum * 100)) : 0

  const htmlParts = [
    '<!DOCTYPE html>',
    '<html lang="zh-CN">',
    '<head>',
    '  <meta charset="UTF-8">',
    '  <meta name="viewport" content="width=device-width, initial-scale=1.0">',
    '  <title>AI 个性化健康报告</title>',
    '  <script src="https://cdnjs.cloudflare.com/ajax/libs/Chart.js/4.4.1/chart.umd.min.js"></script>',
    '  <style>',
    '    * { margin: 0; padding: 0; box-sizing: border-box; }',
    '    body { font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif; background: linear-gradient(135deg, #a7f3d0 0%, #6ee7b7 100%); min-height: 100vh; color: #333; padding: 20px; }',
    '    .report-container { max-width: 1200px; margin: 0 auto; background: rgba(255, 255, 255, 0.95); backdrop-filter: blur(20px); border-radius: 24px; box-shadow: 0 25px 50px rgba(0, 0, 0, 0.15); overflow: hidden; animation: slideInUp 1s ease-out; }',
    '    @keyframes slideInUp { from { opacity: 0; transform: translateY(50px); } to { opacity: 1; transform: translateY(0); } }',
    '    .header { background: linear-gradient(135deg, #a7f3d0 0%, #6ee7b7 100%); color: white; padding: 60px 40px; text-align: center; position: relative; overflow: hidden; }',
    '    .header::before { content: ""; position: absolute; top: -50%; left: -50%; width: 200%; height: 200%; background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 70%); animation: rotate 20s linear infinite; }',
    '    @keyframes rotate { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }',
    '    .header-content { position: relative; z-index: 2; }',
    '    .header h1 { font-size: 3rem; font-weight: 700; margin-bottom: 15px; text-shadow: 0 4px 8px rgba(0,0,0,0.3); animation: fadeInDown 1s ease-out 0.3s both; }',
    '    @keyframes fadeInDown { from { opacity: 0; transform: translateY(-30px); } to { opacity: 1; transform: translateY(0); } }',
    '    .header .subtitle { font-size: 1.2rem; opacity: 0.9; margin-bottom: 30px; animation: fadeInUp 1s ease-out 0.6s both; }',
    '    @keyframes fadeInUp { from { opacity: 0; transform: translateY(30px); } to { opacity: 1; transform: translateY(0); } }',
    '    .score-circle { width: 150px; height: 150px; border-radius: 50%; display: flex; flex-direction: column; align-items: center; justify-content: center; margin: 0 auto; background: linear-gradient(135deg, #10b981, #34d399); box-shadow: 0 15px 30px rgba(16, 185, 129, 0.3); animation: pulse 2s infinite, scaleIn 1s ease-out 0.9s both; }',
    '    @keyframes pulse { 0%, 100% { transform: scale(1); } 50% { transform: scale(1.05); } }',
    '    @keyframes scaleIn { from { opacity: 0; transform: scale(0.5); } to { opacity: 1; transform: scale(1); } }',
    '    .score-number { font-size: 3rem; font-weight: 700; color: white; line-height: 1; text-shadow: 0 2px 4px rgba(0,0,0,0.3); }',
    '    .score-label { font-size: 1rem; color: white; opacity: 0.9; margin-top: 8px; }',
    '    .content { padding: 50px 40px; }',
    '    .section { margin-bottom: 50px; animation: fadeInUp 1s ease-out both; }',
    '    .section:nth-child(1) { animation-delay: 0.1s; }',
    '    .section:nth-child(2) { animation-delay: 0.2s; }',
    '    .section:nth-child(3) { animation-delay: 0.3s; }',
    '    .section:nth-child(4) { animation-delay: 0.4s; }',
    '    .section:nth-child(5) { animation-delay: 0.5s; }',
    '    .section h2 { font-size: 2rem; font-weight: 600; color: #1f2937; margin-bottom: 25px; display: flex; align-items: center; gap: 15px; }',
    '    .section h2::before { content: ""; width: 5px; height: 30px; background: linear-gradient(135deg, #a7f3d0, #6ee7b7); border-radius: 3px; }',
    '    .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 25px; }',
    '    .card { background: rgba(255, 255, 255, 0.9); border: 1px solid rgba(167, 243, 208, 0.3); border-radius: 20px; padding: 25px; transition: all 0.3s ease; backdrop-filter: blur(10px); }',
    '    .card:hover { transform: translateY(-5px); box-shadow: 0 15px 30px rgba(0, 0, 0, 0.1); }',
    '    .kv { display: flex; justify-content: space-between; align-items: center; margin: 12px 0; padding: 8px 0; border-bottom: 1px solid rgba(0,0,0,0.05); }',
    '    .kv:last-child { border-bottom: none; }',
    '    .kv span:first-child { font-weight: 500; color: #6b7280; font-size: 0.95rem; }',
    '    .kv span:last-child { font-weight: 600; color: #1f2937; font-size: 1rem; }',
    '    .charts { display: grid; grid-template-columns: 1fr 1fr; gap: 30px; margin-top: 30px; }',
    '    .chart-container { background: rgba(255, 255, 255, 0.9); border-radius: 20px; padding: 25px; border: 1px solid rgba(167, 243, 208, 0.3); backdrop-filter: blur(10px); }',
    '    .level-badge { padding: 12px 24px; border-radius: 25px; font-weight: 600; font-size: 1rem; display: inline-block; margin-bottom: 15px; background: linear-gradient(135deg, #10b981, #34d399); color: white; box-shadow: 0 8px 16px rgba(16, 185, 129, 0.3); }',
    '    .level-description { font-size: 1.1rem; color: #4b5563; line-height: 1.7; }',
    '    .recommendations { display: flex; flex-direction: column; gap: 20px; }',
    '    .recommendation-item { display: flex; gap: 20px; padding: 25px; background: rgba(16, 185, 129, 0.05); border-radius: 20px; border-left: 5px solid #10b981; transition: all 0.3s ease; }',
    '    .recommendation-item:hover { background: rgba(16, 185, 129, 0.1); transform: translateX(5px); }',
    '    .recommendation-icon { width: 50px; height: 50px; border-radius: 15px; background: linear-gradient(135deg, #10b981, #34d399); display: flex; align-items: center; justify-content: center; color: white; font-size: 1.5rem; flex-shrink: 0; box-shadow: 0 8px 16px rgba(16, 185, 129, 0.3); }',
    '    .recommendation-content h4 { font-size: 1.2rem; font-weight: 600; color: #1f2937; margin: 0 0 10px 0; }',
    '    .recommendation-content p { font-size: 1rem; color: #4b5563; line-height: 1.6; margin: 0; }',
    '    .footer { padding: 40px; background: rgba(249, 250, 251, 0.8); color: #6b7280; font-size: 0.9rem; text-align: center; border-top: 1px solid rgba(229, 231, 235, 0.5); }',
    '    .footer p { margin: 0 0 20px 0; line-height: 1.6; }',
    '    .footer-actions { display: flex; justify-content: center; gap: 20px; margin-top: 25px; }',
    '    .btn { padding: 12px 24px; border: none; border-radius: 12px; font-size: 0.95rem; font-weight: 500; cursor: pointer; transition: all 0.3s ease; text-decoration: none; display: inline-flex; align-items: center; gap: 10px; }',
    '    .btn-primary { background: linear-gradient(135deg, #a7f3d0, #6ee7b7); color: white; box-shadow: 0 8px 16px rgba(167, 243, 208, 0.3); }',
    '    .btn-primary:hover { transform: translateY(-2px); box-shadow: 0 12px 24px rgba(167, 243, 208, 0.4); }',
    '    .btn-secondary { background: rgba(107, 114, 128, 0.1); color: #6b7280; border: 1px solid rgba(107, 114, 128, 0.2); }',
    '    .btn-secondary:hover { background: rgba(107, 114, 128, 0.2); }',
    '    .health-indicators { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 20px; margin-top: 25px; }',
    '    .indicator-card { background: rgba(255, 255, 255, 0.9); border-radius: 15px; padding: 20px; text-align: center; border: 1px solid rgba(167, 243, 208, 0.3); transition: all 0.3s ease; }',
    '    .indicator-card:hover { transform: translateY(-3px); box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1); }',
    '    .indicator-icon { width: 40px; height: 40px; border-radius: 10px; margin: 0 auto 10px; display: flex; align-items: center; justify-content: center; font-size: 1.2rem; }',
    '    .indicator-value { font-size: 1.5rem; font-weight: 600; color: #1f2937; margin-bottom: 5px; }',
    '    .indicator-label { font-size: 0.9rem; color: #6b7280; }',
    '    .goal-cards { display: grid; grid-template-columns: repeat(2, 1fr); gap: 20px; margin-top: 20px; }',
    '    .goal-card { background: rgba(255,255,255,0.95); border: 1px solid rgba(167,243,208,0.35); border-radius: 16px; padding: 20px; backdrop-filter: blur(10px); }',
    '    .goal-card-title { font-size: 1rem; font-weight: 600; color: #374151; margin-bottom: 12px; display: flex; align-items: center; gap: 8px; }',
    '    .goal-card-title .unit { font-weight: 400; color: #6b7280; font-size: 0.9rem; }',
    '    .goal-card-values { display: flex; justify-content: space-between; margin-bottom: 10px; font-size: 0.95rem; }',
    '    .goal-card-values .current { color: #059669; font-weight: 600; }',
    '    .goal-card-values .target { color: #6b7280; }',
    '    .goal-bar-wrap { height: 10px; background: rgba(0,0,0,0.06); border-radius: 5px; overflow: hidden; }',
    '    .goal-bar-fill { height: 100%; border-radius: 5px; background: linear-gradient(90deg, #10b981, #34d399); transition: width 0.6s ease; }',
    '    .goal-bar-fill.over { background: linear-gradient(90deg, #059669, #10b981); }',
    '    .goal-pct { font-size: 0.85rem; color: #6b7280; margin-top: 6px; }',
    '    @media (max-width: 768px) { .charts { grid-template-columns: 1fr; } .goal-cards { grid-template-columns: 1fr; } .grid { grid-template-columns: 1fr; } .footer-actions { flex-direction: column; } .header h1 { font-size: 2rem; } }',
    '  </style>',
    '</head>',
    '<body>',
    '  <div class="report-container">',
    '    <div class="header">',
    '      <div class="header-content">',
    '        <h1>🎯 AI 个性化健康报告</h1>',
    '        <div class="subtitle">生成时间：' + new Date().toLocaleString() + '</div>',
    '        <div class="score-circle">',
    '          <div class="score-number">' + (typeof overallScore === 'object' ? (overallScore.overallScore || 0) : overallScore) + '</div>',
    '          <div class="score-label">综合评分</div>',
    '        </div>',
    '      </div>',
    '    </div>',
    '    <div class="content">',
    '      <div class="section">',
    '        <h2>📊 健康等级评估</h2>',
    '        <div class="level-badge">' + healthLevelText + '</div>',
    '        <div class="level-description">' + healthLevelDescription + '</div>',
    '      </div>',
    '      <div class="section">',
    '        <h2>👤 个人信息档案</h2>',
    '        <div class="grid">',
    '          <div class="card">',
    '            <div class="kv"><span>昵称</span><span>' + (profile?.nickname || '-') + '</span></div>',
    '            <div class="kv"><span>年龄</span><span>' + (profile?.age ?? '-') + ' 岁</span></div>',
    '            <div class="kv"><span>身高</span><span>' + (profile?.height ?? '-') + ' cm</span></div>',
    '            <div class="kv"><span>体重</span><span>' + (profile?.weight ?? '-') + ' kg</span></div>',
    '          </div>',
    '          <div class="card">',
    '            <div class="kv"><span>BMI指数</span><span>' + ((profile?.bmi ?? current?.bmi) || '-') + '</span></div>',
    '            <div class="kv"><span>目标步数</span><span>' + stepGoal + ' 步</span></div>',
    '            <div class="kv"><span>目标睡眠</span><span>' + sleepGoal + ' 小时</span></div>',
    '            <div class="kv"><span>目标饮水</span><span>' + waterGoal + ' ml</span></div>',
    '          </div>',
    '        </div>',
    '      </div>',
    '      <div class="section">',
    '        <h2>📈 今日健康数据</h2>',
    '        <div class="health-indicators">',
    '          <div class="indicator-card">',
    '            <div class="indicator-icon" style="background: linear-gradient(135deg, #10b981, #34d399); color: white;">🚶</div>',
    '            <div class="indicator-value">' + currentSteps + '</div>',
    '            <div class="indicator-label">步数</div>',
    '          </div>',
    '          <div class="indicator-card">',
    '            <div class="indicator-icon" style="background: linear-gradient(135deg, #8b5cf6, #a78bfa); color: white;">😴</div>',
    '            <div class="indicator-value">' + currentSleep + 'h</div>',
    '            <div class="indicator-label">睡眠时长</div>',
    '          </div>',
    '          <div class="indicator-card">',
    '            <div class="indicator-icon" style="background: linear-gradient(135deg, #3b82f6, #60a5fa); color: white;">💧</div>',
    '            <div class="indicator-value">' + currentWater + 'ml</div>',
    '            <div class="indicator-label">饮水量</div>',
    '          </div>',
    '          <div class="indicator-card">',
    '            <div class="indicator-icon" style="background: linear-gradient(135deg, #f59e0b, #fbbf24); color: white;">🚴</div>',
    '            <div class="indicator-value">' + currentExerciseDuration + 'min</div>',
    '            <div class="indicator-label">运动时长</div>',
    '          </div>',
    '        </div>',
    '      </div>',
    '      <div class="section">',
    '        <h2>💓 生理指标详情</h2>',
    '        <div class="grid">',
    '          <div class="card">',
    '            <div class="kv"><span>心率</span><span>' + (today?.heartRate ?? current?.heartRate ?? '-') + ' bpm</span></div>',
    '            <div class="kv"><span>收缩压</span><span>' + (today?.bloodPressureSystolic ?? current?.bloodPressureSystolic ?? '-') + ' mmHg</span></div>',
    '            <div class="kv"><span>舒张压</span><span>' + (today?.bloodPressureDiastolic ?? current?.bloodPressureDiastolic ?? '-') + ' mmHg</span></div>',
    '            <div class="kv"><span>血糖值</span><span>' + (today?.bloodSugar ?? current?.bloodSugar ?? '-') + ' mmol/L</span></div>',
    '          </div>',
    '          <div class="card">',
    '            <div class="kv"><span>心情评分</span><span>' + (today?.moodScore ?? current?.moodScore ?? '-') + '/10</span></div>',
    '            <div class="kv"><span>压力评分</span><span>' + (today?.stressScore ?? current?.stressScore ?? '-') + '/10</span></div>',
    '            <div class="kv"><span>睡眠质量</span><span>' + (today?.sleepQuality ?? current?.sleepQuality ?? '-') + '/10</span></div>',
    '            <div class="kv"><span>运动类型</span><span>' + (today?.exerciseType ?? current?.exerciseType ?? '-') + '</span></div>',
    '          </div>',
    '        </div>',
    '      </div>',
    '      <div class="section">',
    '        <h2>📊 AI 健康评分分析</h2>',
    '        <div class="charts">',
    '          <div class="chart-container">',
    '            <canvas id="radarChart" height="300"></canvas>',
    '          </div>',
    '          <div class="chart-container">',
    '            <h3 style="font-size:1.1rem; margin-bottom:16px; color:#374151;">🎯 目标达成情况</h3>',
    '            <div class="goal-cards">',
    '              <div class="goal-card">',
    '                <div class="goal-card-title">🚶 步数 <span class="unit">(步)</span></div>',
    '                <div class="goal-card-values"><span class="current">' + (currentSteps ?? 0) + '</span> <span class="target">目标 ' + stepGoalNum + '</span></div>',
    '                <div class="goal-bar-wrap"><div class="goal-bar-fill' + (stepPct >= 100 ? ' over' : '') + '" style="width:' + Math.min(100, stepPct) + '%"></div></div>',
    '                <div class="goal-pct">达成 ' + stepPct + '%</div>',
    '              </div>',
    '              <div class="goal-card">',
    '                <div class="goal-card-title">😴 睡眠 <span class="unit">(小时)</span></div>',
    '                <div class="goal-card-values"><span class="current">' + (currentSleep ?? 0) + ' h</span> <span class="target">目标 ' + sleepGoalNum + ' h</span></div>',
    '                <div class="goal-bar-wrap"><div class="goal-bar-fill' + (sleepPct >= 100 ? ' over' : '') + '" style="width:' + Math.min(100, sleepPct) + '%"></div></div>',
    '                <div class="goal-pct">达成 ' + sleepPct + '%</div>',
    '              </div>',
    '              <div class="goal-card">',
    '                <div class="goal-card-title">💧 饮水 <span class="unit">(ml)</span></div>',
    '                <div class="goal-card-values"><span class="current">' + (currentWater ?? 0) + ' ml</span> <span class="target">目标 ' + waterGoalNum + ' ml</span></div>',
    '                <div class="goal-bar-wrap"><div class="goal-bar-fill' + (waterPct >= 100 ? ' over' : '') + '" style="width:' + Math.min(100, waterPct) + '%"></div></div>',
    '                <div class="goal-pct">达成 ' + waterPct + '%</div>',
    '              </div>',
    '              <div class="goal-card">',
    '                <div class="goal-card-title">🚴 运动 <span class="unit">(分钟)</span></div>',
    '                <div class="goal-card-values"><span class="current">' + (currentExerciseDuration ?? 0) + ' min</span> <span class="target">目标 ' + exerciseGoalNum + ' min</span></div>',
    '                <div class="goal-bar-wrap"><div class="goal-bar-fill' + (exercisePct >= 100 ? ' over' : '') + '" style="width:' + Math.min(100, exercisePct) + '%"></div></div>',
    '                <div class="goal-pct">达成 ' + exercisePct + '%</div>',
    '              </div>',
    '            </div>',
    '          </div>',
    '        </div>',
    '      </div>',
    '      <div class="section">',
    '        <h2>💡 个性化健康建议</h2>',
    '        <div class="recommendations">' + recommendationsHtml + '</div>',
    '      </div>',
    '    </div>',
    '    <div class="footer">',
    '      <p>本报告基于您的健康数据生成，仅供参考。如有健康问题，请咨询专业医生。</p>',
    '      <div class="footer-actions">',
    '        <button class="btn btn-primary" onclick="window.print()">📄 打印报告</button>',
    '        <button class="btn btn-secondary" onclick="window.close()">✕ 关闭</button>',
    '      </div>',
    '    </div>',
    '  </div>',
    '  <script>',
    '    document.addEventListener("DOMContentLoaded", function() {',
    '      const radarContainer = document.getElementById("radarChart");',
    '      if (radarContainer) radarContainer.innerHTML = "<div style=\\"text-align: center; padding: 50px; color: #666;\\">正在加载图表...</div>";',
    '      ',
    '      // 等待Chart.js加载',
    '      function initCharts() {',
    '        if (typeof Chart === "undefined") {',
    '          setTimeout(initCharts, 100);',
    '          return;',
    '        }',
    '        ',
    '        try {',
    '          const radarCtx = document.getElementById("radarChart").getContext("2d");',
    '          new Chart(radarCtx, {',
    '            type: "radar",',
    '            data: {',
    '              labels: ["营养","运动","睡眠","生活方式","综合"],',
    '              datasets: [{',
    '                label: "评分",',
    '                data: [' + nutritionScore + ', ' + exerciseScore + ', ' + sleepScore + ', ' + lifestyleScore + ', ' + (typeof overallScore === "object" ? (overallScore.overallScore || 0) : overallScore) + '],',
    '                backgroundColor: "rgba(16, 185, 129, 0.2)",',
    '                borderColor: "rgba(16, 185, 129, 1)",',
    '                pointBackgroundColor: "rgba(16, 185, 129, 1)",',
    '                pointBorderColor: "#fff",',
    '                pointBorderWidth: 3,',
    '                pointRadius: 8,',
    '                borderWidth: 3',
    '              }]',
    '            },',
    '            options: {',
    '              responsive: true,',
    '              maintainAspectRatio: false,',
    '              animation: { duration: 1500, easing: "easeOutQuart" },',
    '              scales: {',
    '                r: {',
    '                  suggestedMin: 0,',
    '                  suggestedMax: 100,',
    '                  grid: { color: "rgba(0,0,0,0.1)" },',
    '                  pointLabels: { font: { size: 14, weight: "500" } }',
    '                }',
    '              },',
    '              plugins: {',
    '                legend: { display: false }',
    '              }',
    '            }',
    '          });',
    '        } catch (error) {',
    '          console.error("雷达图初始化失败:", error);',
    '          const radarContainer = document.getElementById("radarChart");',
    '          if (radarContainer) radarContainer.innerHTML = "<div style=\\"text-align: center; padding: 50px; color: #f56c6c;\\">雷达图加载失败</div>";',
    '        }',
    '      }',
    '      ',
    '      // 延迟初始化图表',
    '      setTimeout(initCharts, 1000);',
    '    });',
    '  </script>',
    '</body>',
    '</html>'
  ]
  
  return htmlParts.join('\n')
}

// 生成建议HTML
export const generateRecommendationsHtml = (score, today, current) => {
  const recommendations = []
  const steps = today?.steps || current?.steps || 0
  const sleepTime = today?.sleepTime || current?.sleepTime || 0
  const waterIntake = today?.waterIntake || current?.waterIntake || 0
  const moodScore = today?.moodScore || current?.moodScore || 5
  const stressScore = today?.stressScore || current?.stressScore || 5
  const heartRate = today?.heartRate || current?.heartRate || 0
  const bloodSugar = today?.bloodSugar || current?.bloodSugar || 0
  const exerciseDuration = today?.exerciseDuration || current?.exerciseDuration || 0
  
  // 运动相关建议
  if (steps < 8000) {
    recommendations.push('<div class="recommendation-item"><div class="recommendation-icon">🚶</div><div class="recommendation-content"><h4>增加日常活动</h4><p>建议每天步行至少8000步，可以尝试爬楼梯、散步、骑自行车等方式增加活动量。</p></div></div>')
  }
  
  if (exerciseDuration < 30) {
    recommendations.push('<div class="recommendation-item"><div class="recommendation-icon">🏃</div><div class="recommendation-content"><h4>增加运动强度</h4><p>建议每天进行至少30分钟的中等强度运动，如跑步、游泳、健身等。</p></div></div>')
  }
  
  // 睡眠相关建议
  if (sleepTime < 7 || sleepTime > 9) {
    recommendations.push('<div class="recommendation-item"><div class="recommendation-icon">😴</div><div class="recommendation-content"><h4>改善睡眠质量</h4><p>建议保持7-9小时的规律睡眠，睡前避免使用电子设备，营造良好的睡眠环境。</p></div></div>')
  }
  
  // 饮食相关建议
  if (waterIntake < 1500) {
    recommendations.push('<div class="recommendation-item"><div class="recommendation-icon">💧</div><div class="recommendation-content"><h4>增加水分摄入</h4><p>建议每天饮水1500-2000ml，可以设置提醒来保持规律饮水。</p></div></div>')
  }
  
  recommendations.push('<div class="recommendation-item"><div class="recommendation-icon">🥗</div><div class="recommendation-content"><h4>均衡饮食</h4><p>建议多吃蔬菜水果，减少高糖高脂食物，保持营养均衡。</p></div></div>')
  
  // 心理健康建议
  if (moodScore < 6) {
    recommendations.push('<div class="recommendation-item"><div class="recommendation-icon">😊</div><div class="recommendation-content"><h4>关注心理健康</h4><p>建议进行适当的放松活动，如冥想、听音乐、与朋友交流等来改善心情。</p></div></div>')
  }
  
  if (stressScore > 7) {
    recommendations.push('<div class="recommendation-item"><div class="recommendation-icon">🧘</div><div class="recommendation-content"><h4>缓解压力</h4><p>建议通过深呼吸、瑜伽、冥想等方式来缓解压力，保持心理平衡。</p></div></div>')
  }
  
  // 生理指标建议
  if (heartRate > 0 && (heartRate < 60 || heartRate > 100)) {
    recommendations.push('<div class="recommendation-item"><div class="recommendation-icon">❤️</div><div class="recommendation-content"><h4>关注心率</h4><p>您的心率不在正常范围内，建议咨询医生并调整生活方式。</p></div></div>')
  }
  
  if (bloodSugar > 0 && bloodSugar > 7.0) {
    recommendations.push('<div class="recommendation-item"><div class="recommendation-icon">🍯</div><div class="recommendation-content"><h4>控制血糖</h4><p>您的血糖偏高，建议减少糖分摄入，增加运动，必要时咨询医生。</p></div></div>')
  }
  
  // 通用健康建议
  recommendations.push('<div class="recommendation-item"><div class="recommendation-icon">📱</div><div class="recommendation-content"><h4>定期体检</h4><p>建议每年进行一次全面体检，及时发现和预防健康问题。</p></div></div>')
  
  recommendations.push('<div class="recommendation-item"><div class="recommendation-icon">🌞</div><div class="recommendation-content"><h4>规律作息</h4><p>保持规律的作息时间，早睡早起，有助于维持身体健康。</p></div></div>')
  
  // 如果没有特定问题，给出积极建议
  if (recommendations.length <= 2) {
    recommendations.push('<div class="recommendation-item"><div class="recommendation-icon">✅</div><div class="recommendation-content"><h4>保持良好状态</h4><p>您的各项健康指标都很好，请继续保持健康的生活方式！</p></div></div>')
  }
  
  return recommendations.join('')
}
