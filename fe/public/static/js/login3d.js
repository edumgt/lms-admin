// Animated 3D background for the login screen (Three.js, vendored in /static/vendor/three).
// A slowly tumbling wireframe shape, orbiting rings and a drifting particle field in the brand gradient;
// the camera follows the pointer a little. Honors prefers-reduced-motion and falls back to the CSS
// gradient when WebGL is unavailable.

// Brighter steps of the brand hues: the scene sits on a near-black background.
const COLORS = { indigo: 0x138ecc, violet: 0x28a9e8, cyan: 0x7ee3d0, pink: 0x5fd5c8 };
const BG = 0x040a12;

export function startLoginBackground(canvas) {
  const THREE = window.THREE;
  if (!THREE || !canvas) return () => {};
  const reduced = window.matchMedia?.('(prefers-reduced-motion: reduce)').matches;
  // No WebGL (old GPU, remote desktop, headless): keep the CSS gradient, without THREE's console noise.
  const probe = document.createElement('canvas');
  if (!(probe.getContext('webgl2') || probe.getContext('webgl'))) return () => {};

  let renderer;
  try {
    renderer = new THREE.WebGLRenderer({ canvas, antialias: true, alpha: true, powerPreference: 'low-power' });
  } catch {
    return () => {};
  }
  renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2));

  const scene = new THREE.Scene();
  scene.fog = new THREE.Fog(BG, 16, 34);
  const camera = new THREE.PerspectiveCamera(50, 1, 0.1, 100);
  camera.position.set(0, 0, 16);

  // --- hero shape: layered icosahedra, wireframe over a translucent core
  const hero = new THREE.Group();
  const core = new THREE.Mesh(
    new THREE.IcosahedronGeometry(3.2, 1),
    new THREE.MeshPhysicalMaterial({ color: 0x138ecc, emissive: 0x083452, transparent: true, opacity: 0.35, roughness: 0.25, metalness: 0.2, flatShading: true }),
  );
  const wire = new THREE.Mesh(
    new THREE.IcosahedronGeometry(3.3, 1),
    new THREE.MeshBasicMaterial({ color: COLORS.violet, wireframe: true, transparent: true, opacity: 0.85 }),
  );
  const outer = new THREE.Mesh(
    new THREE.IcosahedronGeometry(4.6, 0),
    new THREE.MeshBasicMaterial({ color: COLORS.cyan, wireframe: true, transparent: true, opacity: 0.35 }),
  );
  hero.add(core, wire, outer);
  hero.position.set(4.5, 0.6, 0);
  scene.add(hero);

  // --- orbit rings
  const rings = new THREE.Group();
  [[6.2, COLORS.cyan, 0.7], [7.4, COLORS.pink, 0.5], [8.8, COLORS.indigo, 0.4]].forEach(([r, color, opacity], i) => {
    const ring = new THREE.Mesh(
      new THREE.TorusGeometry(r, 0.03, 8, 160),
      new THREE.MeshBasicMaterial({ color, transparent: true, opacity }),
    );
    ring.rotation.set(Math.PI / 2.4 + i * 0.35, i * 0.5, 0);
    rings.add(ring);
  });
  rings.position.copy(hero.position);
  scene.add(rings);

  // --- particle field
  const COUNT = 420;
  const positions = new Float32Array(COUNT * 3);
  const speeds = new Float32Array(COUNT);
  for (let i = 0; i < COUNT; i++) {
    positions[i * 3] = (Math.random() - 0.5) * 44;
    positions[i * 3 + 1] = (Math.random() - 0.5) * 26;
    positions[i * 3 + 2] = (Math.random() - 0.5) * 18 - 4;
    speeds[i] = 0.2 + Math.random() * 0.8;
  }
  const particleGeo = new THREE.BufferGeometry();
  particleGeo.setAttribute('position', new THREE.BufferAttribute(positions, 3));
  const particles = new THREE.Points(particleGeo, new THREE.PointsMaterial({
    color: 0x9cefe0, size: 0.11, transparent: true, opacity: 0.9, sizeAttenuation: true, depthWrite: false,
  }));
  scene.add(particles);

  // --- small satellites
  const satellites = [];
  const satGeo = new THREE.OctahedronGeometry(0.45, 0);
  [[-9, 4, -3, COLORS.pink], [-6, -4.5, -1, COLORS.cyan], [11, -5, -5, COLORS.violet], [-12, -1, -6, COLORS.indigo]].forEach(([x, y, z, color], i) => {
    const m = new THREE.Mesh(satGeo, new THREE.MeshBasicMaterial({ color, wireframe: true, transparent: true, opacity: 0.9 }));
    m.position.set(x, y, z);
    m.userData = { base: [x, y, z], phase: i * 1.7 };
    satellites.push(m);
    scene.add(m);
  });

  scene.add(new THREE.AmbientLight(0x51c4d4, 0.6));
  const key = new THREE.DirectionalLight(0xb4f5ea, 1.2);
  key.position.set(5, 8, 10);
  scene.add(key);

  const pointer = { x: 0, y: 0, tx: 0, ty: 0 };
  const onPointer = (e) => {
    const p = e.touches ? e.touches[0] : e;
    pointer.tx = (p.clientX / window.innerWidth - 0.5) * 2;
    pointer.ty = (p.clientY / window.innerHeight - 0.5) * 2;
  };
  window.addEventListener('pointermove', onPointer, { passive: true });

  function resize() {
    const w = canvas.clientWidth || window.innerWidth;
    const h = canvas.clientHeight || window.innerHeight;
    renderer.setSize(w, h, false);
    camera.aspect = w / h;
    camera.updateProjectionMatrix();
    // keep the hero to the right of the card on wide screens, behind it on narrow ones
    const wide = w > 900;
    hero.position.x = wide ? 4.5 : 0;
    rings.position.x = hero.position.x;
    hero.scale.setScalar(wide ? 1 : 0.8);
  }
  window.addEventListener('resize', resize);
  resize();

  let frame = 0;
  let running = true;
  const clock = new THREE.Clock();
  function render() {
    const t = clock.getElapsedTime();
    hero.rotation.x = t * 0.12;
    hero.rotation.y = t * 0.18;
    outer.rotation.y = -t * 0.08;
    rings.rotation.z = t * 0.05;
    rings.children.forEach((r, i) => { r.rotation.y = t * (0.06 + i * 0.02); });
    satellites.forEach((m) => {
      const { base, phase } = m.userData;
      m.position.y = base[1] + Math.sin(t * 0.6 + phase) * 0.6;
      m.rotation.x = t * 0.4 + phase;
      m.rotation.y = t * 0.3;
    });
    const pos = particleGeo.attributes.position.array;
    for (let i = 0; i < COUNT; i++) {
      pos[i * 3 + 1] += speeds[i] * 0.004;
      if (pos[i * 3 + 1] > 13) pos[i * 3 + 1] = -13;
    }
    particleGeo.attributes.position.needsUpdate = true;

    pointer.x += (pointer.tx - pointer.x) * 0.04;
    pointer.y += (pointer.ty - pointer.y) * 0.04;
    camera.position.x = pointer.x * 1.2;
    camera.position.y = -pointer.y * 0.8;
    camera.lookAt(0, 0, 0);

    renderer.render(scene, camera);
    if (running && !reduced) frame = requestAnimationFrame(render);
  }
  render(); // reduced motion: a single still frame

  const onVisibility = () => {
    if (document.hidden) { cancelAnimationFrame(frame); running = false; }
    else if (!running && !reduced) { running = true; render(); }
  };
  document.addEventListener('visibilitychange', onVisibility);

  return () => {
    running = false;
    cancelAnimationFrame(frame);
    window.removeEventListener('pointermove', onPointer);
    window.removeEventListener('resize', resize);
    document.removeEventListener('visibilitychange', onVisibility);
    scene.traverse((o) => { o.geometry?.dispose?.(); if (o.material) (Array.isArray(o.material) ? o.material : [o.material]).forEach((m) => m.dispose()); });
    renderer.dispose();
  };
}
