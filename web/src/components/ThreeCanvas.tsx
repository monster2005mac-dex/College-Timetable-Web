"use client";

import { useEffect, useRef } from "react";
import * as THREE from "three";

export default function ThreeCanvas() {
  const mountRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const mount = mountRef.current;
    if (!mount) return;

    const scene = new THREE.Scene();
    const camera = new THREE.PerspectiveCamera(
      55,
      mount.clientWidth / mount.clientHeight,
      0.1,
      1000
    );
    camera.position.z = 5.8;

    const renderer = new THREE.WebGLRenderer({ alpha: true, antialias: true });
    renderer.setSize(mount.clientWidth, mount.clientHeight);
    renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2));
    mount.appendChild(renderer.domElement);

    const coreGroup = new THREE.Group();
    scene.add(coreGroup);

    // Inner Cyber TorusKnot Core
    const knotGeo = new THREE.TorusKnotGeometry(1.15, 0.32, 120, 18);
    const knotMat = new THREE.MeshPhysicalMaterial({
      color: 0x00f5d4,
      emissive: 0x003d36,
      metalness: 0.45,
      roughness: 0.18,
      wireframe: false,
      transparent: true,
      opacity: 0.85,
    });
    const knotMesh = new THREE.Mesh(knotGeo, knotMat);
    coreGroup.add(knotMesh);

    // Outer Geodesic Wireframe Cage
    const cageGeo = new THREE.IcosahedronGeometry(2.15, 1);
    const cageMat = new THREE.MeshBasicMaterial({
      color: 0x5b6cff,
      wireframe: true,
      transparent: true,
      opacity: 0.42,
    });
    const cageMesh = new THREE.Mesh(cageGeo, cageMat);
    coreGroup.add(cageMesh);

    // Dual Telemetry Orbital Rings
    const ringGeo1 = new THREE.TorusGeometry(2.65, 0.018, 12, 96);
    const ringMat1 = new THREE.MeshBasicMaterial({
      color: 0x00f5d4,
      transparent: true,
      opacity: 0.55,
    });
    const ring1 = new THREE.Mesh(ringGeo1, ringMat1);
    ring1.rotation.x = Math.PI / 3;
    coreGroup.add(ring1);

    const ringGeo2 = new THREE.TorusGeometry(2.95, 0.014, 12, 96);
    const ringMat2 = new THREE.MeshBasicMaterial({
      color: 0xa3ff12,
      transparent: true,
      opacity: 0.35,
    });
    const ring2 = new THREE.Mesh(ringGeo2, ringMat2);
    ring2.rotation.y = Math.PI / 4;
    coreGroup.add(ring2);

    // Lighting
    scene.add(new THREE.AmbientLight(0xffffff, 0.7));

    const cyanLight = new THREE.PointLight(0x00f5d4, 4, 100);
    cyanLight.position.set(5, 5, 5);
    scene.add(cyanLight);

    const indigoLight = new THREE.PointLight(0x5b6cff, 4, 100);
    indigoLight.position.set(-5, -4, 5);
    scene.add(indigoLight);

    // Spatial Particle Grid
    const particleCount = 260;
    const particleGeometry = new THREE.BufferGeometry();
    const positions = new Float32Array(particleCount * 3);
    for (let i = 0; i < particleCount * 3; i++) {
      positions[i] = (Math.random() - 0.5) * 16;
    }
    particleGeometry.setAttribute(
      "position",
      new THREE.BufferAttribute(positions, 3)
    );
    const particleMaterial = new THREE.PointsMaterial({
      color: 0x00f5d4,
      size: 0.045,
      transparent: true,
      opacity: 0.6,
    });
    const particles = new THREE.Points(particleGeometry, particleMaterial);
    scene.add(particles);

    let mouseX = 0;
    let mouseY = 0;
    const onMouseMove = (event: MouseEvent) => {
      mouseX = (event.clientX / window.innerWidth - 0.5) * 2;
      mouseY = (event.clientY / window.innerHeight - 0.5) * 2;
    };
    window.addEventListener("mousemove", onMouseMove);

    let animationFrameId: number;
    const animate = () => {
      animationFrameId = requestAnimationFrame(animate);

      knotMesh.rotation.x += 0.006;
      knotMesh.rotation.y += 0.009;
      cageMesh.rotation.x -= 0.003;
      cageMesh.rotation.y -= 0.005;
      ring1.rotation.z += 0.007;
      ring2.rotation.z -= 0.005;
      particles.rotation.y += 0.0008;

      coreGroup.rotation.y += (mouseX * 0.6 - coreGroup.rotation.y) * 0.05;
      coreGroup.rotation.x += (mouseY * 0.45 - coreGroup.rotation.x) * 0.05;

      renderer.render(scene, camera);
    };
    animate();

    const handleResize = () => {
      if (!mount) return;
      camera.aspect = mount.clientWidth / mount.clientHeight;
      camera.updateProjectionMatrix();
      renderer.setSize(mount.clientWidth, mount.clientHeight);
    };
    window.addEventListener("resize", handleResize);

    return () => {
      window.removeEventListener("mousemove", onMouseMove);
      window.removeEventListener("resize", handleResize);
      cancelAnimationFrame(animationFrameId);
      renderer.dispose();
      if (mount && renderer.domElement) {
        mount.removeChild(renderer.domElement);
      }
    };
  }, []);

  return <div ref={mountRef} className="w-full h-[360px] md:h-[440px] relative" />;
}
