"""Run with: python3 -m unittest discover -s wiki/tests"""

import re
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

import build  # noqa: E402
from content.creatures import BY_ID, CREATURES, MOST  # noqa: E402
from generator import components as c  # noqa: E402
from generator import site  # noqa: E402
from generator.mod_data import ModData, average_presence  # noqa: E402


class ModDataTest(unittest.TestCase):
    def setUp(self):
        self.data = ModData()

    def test_creature_inherits_from_its_parent(self):
        child = self.data.creature("cybermondan")
        self.assertEqual(24, child["max_health"])
        self.assertEqual(self.data.creature("cybus_cyberman")["follow_range"], child["follow_range"])

    def test_presence_averages_over_the_number_of_rolls(self):
        self.assertAlmostEqual(0.5, average_presence(0.5, (1, 1)))
        self.assertAlmostEqual((0.5 + 0.75) / 2, average_presence(0.5, (1, 2)))

    def test_upcoming_content_stops_being_marked_after_the_next_release(self):
        self.data.properties = {"mod_version": "1.9.0"}
        self.assertTrue(self.data.is_upcoming("1.9.0"))
        self.assertFalse(self.data.is_upcoming(None))
        self.data.properties = {"mod_version": "1.10.0"}
        self.assertFalse(self.data.is_upcoming("1.9.0"))


class ContentTest(unittest.TestCase):
    def test_every_creature_in_the_mod_has_a_page(self):
        self.assertEqual(c.data.creature_names, sorted(BY_ID))

    def test_bars_are_measured_against_the_strongest_creature(self):
        for stat, most in MOST.items():
            self.assertEqual(most, max(creature.stats[stat] for creature in CREATURES), stat)

    def test_every_structure_loot_table_is_shown(self):
        from content.structures import STRUCTURES
        root = Path(__file__).resolve().parents[2] / "dwm/src/main/resources/data/dwm/loot_table/chests"
        tables = {p.relative_to(root).with_suffix("").as_posix() for p in root.rglob("*.json")}
        shown = {s.chest for s in STRUCTURES if s.chest} | {"mondas/conversion_facility_vault"}
        self.assertEqual(tables, shown)


class SiteTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.folder = tempfile.TemporaryDirectory()
        cls.output = Path(cls.folder.name) / "dist"
        cls.pages = build.all_pages()
        site.write(cls.pages, cls.output)

    @classmethod
    def tearDownClass(cls):
        cls.folder.cleanup()

    def test_links_images_and_search_entries_all_resolve(self):
        self.assertEqual([], site.problems(self.output))

    def test_checker_reports_a_broken_link(self):
        page = self.output / "broken.html"
        page.write_text('<a href="nowhere.html">x</a>', encoding="utf-8")
        self.addCleanup(page.unlink)
        self.assertIn("broken.html: nowhere.html does not exist", site.problems(self.output))

    def test_every_page_can_be_found_by_search(self):
        found = {entry[2] for entry in site.search_index(self.pages)}
        self.assertEqual({p.path for p in self.pages} - {"404.html"}, {f for f in found if "#" not in f})

    def test_pages_work_under_any_path_except_the_404_page(self):
        for page in self.output.rglob("*.html"):
            absolute = re.findall(r'(?:href|src)="(/[^"]*)"', page.read_text(encoding="utf-8"))
            if page.name == "404.html":
                self.assertTrue(all(path.startswith(site.BASE_PATH) for path in absolute))
            else:
                self.assertEqual([], absolute, page.name)


if __name__ == "__main__":
    unittest.main()
